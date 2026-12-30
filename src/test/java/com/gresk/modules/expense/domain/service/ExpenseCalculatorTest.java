package com.gresk.modules.expense.domain.service;

import com.gresk.modules.expense.domain.exception.ExpenseRuleException;
import com.gresk.modules.expense.domain.model.Expense;
import com.gresk.modules.expense.domain.model.ExpenseStatus;
import com.gresk.modules.expense.domain.model.valueobject.ArtistFee;
import com.gresk.modules.expense.domain.model.valueobject.ArtistFee.Installment;
import com.gresk.modules.expense.domain.model.valueobject.ArtistFee.Settlement;
import com.gresk.modules.expense.domain.model.valueobject.ArtistFeeExtras;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseDetails;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseLine;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseRegister;
import com.gresk.modules.expense.domain.model.valueobject.Production;
import com.gresk.modules.finance.api.CostSubcategory;
import com.gresk.modules.finance.api.WithholdingKind;
import com.gresk.shared.domain.id.PromoterId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ExpenseCalculatorTest {

    private static final UUID CONTRACT = UUID.randomUUID();
    private static final UUID SHOW = UUID.randomUUID();
    private static final PromoterId PROMOTER = PromoterId.of(UUID.randomUUID());
    private static final LocalDate TODAY = LocalDate.of(2026, 6, 1);
    /** Sin IVA. */
    private static final BigDecimal BOX_OFFICE = new BigDecimal("2000");

    @Test
    void gasto_sumaElIvaYRestaLaRetencion() {
        ExpenseLine line = line(details("1000", null, "1200", TODAY.minusDays(1)));
        assertThat(line.vatAmount()).isEqualByComparingTo("252");
        assertThat(line.withholdingAmount()).isEqualByComparingTo("228");
        assertThat(line.total()).isEqualByComparingTo("1224");
        assertThat(line.pending()).isEqualByComparingTo("1224");
        assertThat(line.nextPayment().label()).isEqualTo("Importe completo");
        assertThat(line.overdue()).isTrue();
        assertThat(line.iban()).isEqualTo("RECORDADO");
        assertThat(line.fromContract()).isFalse();
    }

    @Test
    void porcentajeDeLaTaquilla_seCalculaConLoVendido() {
        ExpenseLine line = line(details(null, "10", null, null));
        assertThat(line.budget()).isEqualByComparingTo("200");
        assertThat(line.variable()).isTrue();
        assertThat(line.nextPayment()).isNull();
        assertThat(line.overdue()).isFalse();
    }

    @Test
    void laComisionDeVenta_vaSobreLoQuePagaElPublico() {
        ExpenseLine line = line(ExpenseDetails.of(CostSubcategory.TICKETING_COMMISSION, "Ticketera", null, null, BigDecimal.TEN, null, null, null, null, null,
                null, null));
        assertThat(line.budget()).isEqualByComparingTo("220");
    }

    @Test
    void cacheSinFirmar_noSeDebeNada() {
        ExpenseLine line = artist(fee(false, null, null, null));
        assertThat(line.status()).isEqualTo(ExpenseStatus.MISSING);
        assertThat(line.actual()).isNull();
        assertThat(line.pending()).isZero();
        assertThat(line.forecast()).isEqualByComparingTo("3000");
    }

    @Test
    void cacheFirmado_descuentaLosAnticipos_yPagaElSiguientePlazo() {
        Installment paid = installment("PAID", "1000", TODAY.minusDays(30), "150");
        Installment next = installment("PENDING", "500", TODAY.minusDays(1), null);
        Installment later = installment("PENDING", "1500", TODAY.plusDays(30), null);
        ExpenseLine line = artist(fee(true, "IRPF_DOMESTIC", null, null, later, paid, next));

        assertThat(line.withholdingRate()).isEqualByComparingTo("15");
        assertThat(line.paid()).isEqualByComparingTo("850");
        assertThat(line.pending()).isEqualByComparingTo("1700");
        assertThat(line.nextPayment().installmentId()).isEqualTo(next.id());
        assertThat(line.nextPayment().amount()).isEqualByComparingTo("425");
        assertThat(line.nextPayment().label()).isEqualTo("Anticipo");
        assertThat(line.overdue()).isTrue();
        assertThat(line.status()).isEqualTo(ExpenseStatus.APPROVED);
        assertThat(line.paidDate()).isEqualTo(paid.paidDate());
    }

    @Test
    void cacheLiquidado_mandaLaLiquidacion() {
        ExpenseLine draft = artist(fee(true, null, null, settlement("DRAFT")));
        assertThat(draft.status()).isEqualTo(ExpenseStatus.REVIEW);
        assertThat(draft.actual()).isEqualByComparingTo("3500");
        assertThat(draft.nextPayment().label()).isEqualTo("Resto del caché");
        assertThat(draft.withholdingRate()).isNull();

        ExpenseLine paid = artist(fee(true, "IRNR_NON_RESIDENT", null, settlement("PAID"), installment("PAID", "500", TODAY, null)));
        assertThat(paid.status()).isEqualTo(ExpenseStatus.PAID);
        assertThat(paid.pending()).isZero();
        assertThat(paid.paid()).isEqualByComparingTo("2780"); // 500 anotados y los otros 3000 menos el 24 %
        assertThat(paid.documentName()).isEqualTo("C-1-firmado.pdf");
    }

    @Test
    void retencion_mandaLaQueEscribeLaPromotora_yDespuesLaDelContrato() {
        ArtistFee fee = fee(true, "IRPF_DOMESTIC", new BigDecimal("7"), null);
        assertThat(artist(fee).withholdingRate()).isEqualByComparingTo("7");
        ArtistFeeExtras extras = ArtistFeeExtras.of(PROMOTER, artist(fee), new BigDecimal("10"), new BigDecimal("19"), null, " nota ");
        ExpenseLine line = ExpenseCalculator.line(fee, extras, "RECORDADO", TODAY);
        assertThat(line.withholdingRate()).isEqualByComparingTo("19");
        assertThat(line.vatRate()).isEqualByComparingTo("10");
        assertThat(line.note()).isEqualTo("nota");
        assertThat(line.iban()).isEqualTo("RECORDADO");
        assertThat(fee(true, "EU_REVERSE_CHARGE", null, null).defaultWithholdingRate()).isNull();
    }

    @Test
    void tipoDeRetencion_segunElContrato() {
        assertThat(fee(true, null, null, null).withholdingKind(null)).isEqualTo(WithholdingKind.NONE);
        assertThat(fee(true, null, null, null).withholdingKind(BigDecimal.TEN)).isEqualTo(WithholdingKind.IRPF_DOMESTIC);
        assertThat(fee(true, "IRNR_NON_RESIDENT", null, null).withholdingKind(BigDecimal.TEN)).isEqualTo(WithholdingKind.IRNR_NON_RESIDENT);
    }

    @Test
    void totales_yLoQueImpideCerrar() {
        ExpenseLine missing = line(details("100", null, null, null));
        ExpenseLine variable = line(details(null, "10", null, null));
        ExpenseLine review = line(details(null, null, "50", null));
        ExpenseLine unsigned = artist(fee(false, null, null, null));
        ExpenseLine draft = artist(fee(true, null, null, settlement("DRAFT")));
        ExpenseRegister register = ExpenseRegister.of(production("EN_VENTA", null), List.of(unsigned, draft, missing, variable, review));

        assertThat(register.totals().actual()).isEqualByComparingTo("3550");
        assertThat(register.totals().estimated()).isEqualByComparingTo("3300");
        assertThat(register.totals().variableCosts()).isEqualByComparingTo("200");
        assertThat(register.totals().fixedCosts()).isEqualByComparingTo("6650");
        assertThat(register.totals().missing()).isEqualTo(3);
        assertThat(register.totals().toReview()).isEqualTo(2);
        assertThat(register.totals().unpaid()).isEqualTo(2);
        assertThat(register.closingBlockers()).extracting(ExpenseRegister.Blocker::message).containsExactly(
                "Podrás cerrar la producción cuando el concierto haya terminado.", "Falta firmar el contrato de Banda",
                "Falta aprobar la liquidación de Banda", "Falta la factura de Sala", "Falta la factura de Sala", "Falta revisar la factura de Sala");
        assertThatThrownBy(register::requireClosable).isInstanceOf(ExpenseRuleException.class).hasMessageContaining(". Falta firmar");
    }

    @Test
    void cerrada_noSePuedeCerrarOtraVez_niApuntarNada() {
        Production.Closing closing = new Production.Closing(1, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ZERO, Instant.EPOCH);
        ExpenseRegister closed = ExpenseRegister.of(production("LIQUIDADO", closing), List.of(line(details("100", null, null, null))));
        assertThat(closed.closingBlockers()).isEmpty();
        assertThatThrownBy(closed::requireClosable).isInstanceOf(ExpenseRuleException.class).hasMessageContaining("ya está cerrada");
        assertThatThrownBy(closed::requireOpen).isInstanceOf(ExpenseRuleException.class);
        ExpenseRegister.of(production("FINALIZADO", null), List.of()).requireClosable();
    }

    private static ExpenseLine line(ExpenseDetails details) {
        return ExpenseCalculator.line(Expense.create(PROMOTER, SHOW, details, Instant.EPOCH), production("EN_VENTA", null), "RECORDADO", TODAY);
    }

    private static ExpenseDetails details(String budget, String percentage, String actual, LocalDate due) {
        return ExpenseDetails.of(CostSubcategory.VENUE_RENTAL, "Sala", null, number(budget), number(percentage), number(actual), new BigDecimal("21"),
                new BigDecimal("19"), due, null, null, null);
    }

    private static ExpenseLine artist(ArtistFee fee) {
        return ExpenseCalculator.line(fee, null, null, TODAY);
    }

    private static ArtistFee fee(boolean signed, String withholdingType, BigDecimal withholdingRate, Settlement settlement, Installment... installments) {
        return new ArtistFee(CONTRACT, SHOW, "C-1", signed ? "SIGNED" : "SENT", signed, "Banda", new BigDecimal("3000"), withholdingType, withholdingRate,
                signed, settlement, List.of(installments));
    }

    private static Settlement settlement(String status) {
        return new Settlement(UUID.randomUUID(), status, "FLAT_FEE", BOX_OFFICE, new BigDecimal("3500"), null, new BigDecimal("3500"));
    }

    private static Installment installment(String status, String amount, LocalDate date, String withheld) {
        return new Installment(UUID.randomUUID(), "DEPOSIT", null, new BigDecimal(amount), date, status, "PAID".equals(status) ? date : null, number(withheld));
    }

    private static Production production(String status, Production.Closing closing) {
        return new Production(SHOW, "Bolo", status, null, null, 0, 0, BOX_OFFICE.multiply(new BigDecimal("1.1")), BigDecimal.TEN, BigDecimal.ZERO, "EUR", closing);
    }

    private static BigDecimal number(String value) {
        return value == null ? null : new BigDecimal(value);
    }
}
