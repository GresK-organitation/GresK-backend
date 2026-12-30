package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.contract.api.ContractApi;
import com.gresk.modules.contract.api.ContractView;
import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.finance.api.ArtistPayment;
import com.gresk.modules.finance.api.CostSubcategory;
import com.gresk.modules.finance.api.ProductionAccounts;
import com.gresk.modules.finance.api.ProductionCost;
import com.gresk.modules.finance.api.ProductionCostProvider;
import com.gresk.modules.finance.api.WithholdingKind;
import com.gresk.modules.finance.application.command.CorrectSettlementCommand;
import com.gresk.modules.finance.application.command.CreateSettlementAgreementCommand;
import com.gresk.modules.finance.application.command.PayInstallmentCommand;
import com.gresk.modules.finance.application.command.ScheduleDepositCommand;
import com.gresk.modules.finance.application.dto.SettlementDetails;
import com.gresk.modules.finance.application.query.CalculateWithholdingQuery;
import com.gresk.modules.finance.domain.exception.FinanceCurrencyMismatchException;
import com.gresk.modules.finance.domain.exception.InvalidInstallmentException;
import com.gresk.modules.finance.domain.exception.InvalidInstallmentStatusTransitionException;
import com.gresk.modules.finance.domain.exception.InvalidSettlementStatusTransitionException;
import com.gresk.modules.finance.domain.exception.LinkedContractNotEligibleException;
import com.gresk.modules.finance.domain.exception.PaymentInstallmentNotFoundException;
import com.gresk.modules.finance.domain.exception.SettlementAgreementAlreadyActiveException;
import com.gresk.modules.finance.domain.exception.SettlementAgreementNotFoundException;
import com.gresk.modules.finance.domain.exception.SettlementBeforeEventException;
import com.gresk.modules.finance.domain.exception.SettlementNotFoundException;
import com.gresk.modules.finance.domain.exception.SettlementOutdatedException;
import com.gresk.modules.finance.domain.exception.TicketingCommissionMissingException;
import com.gresk.modules.finance.domain.model.InstallmentStatus;
import com.gresk.modules.finance.domain.model.PaymentInstallment;
import com.gresk.modules.finance.domain.model.PaymentInstallmentId;
import com.gresk.modules.finance.domain.model.Settlement;
import com.gresk.modules.finance.domain.model.SettlementAgreement;
import com.gresk.modules.finance.domain.model.SettlementAgreementStatus;
import com.gresk.modules.finance.domain.model.SettlementStatus;
import com.gresk.modules.finance.domain.model.valueobject.PercentageBase;
import com.gresk.modules.finance.domain.model.valueobject.SettlementArtist;
import com.gresk.modules.finance.domain.model.valueobject.SettlementDealType;
import com.gresk.modules.ticket.api.TicketApi;
import com.gresk.modules.ticket.api.TicketSalesView;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.valueobject.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SettlementServicesTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID EVENT = UUID.randomUUID();
    private static final UUID CONTRACT = UUID.randomUUID();
    private static final LocalDate TODAY = FinanceCalendar.today();

    private final InMemoryFinance db = new InMemoryFinance();
    private final EventApi events = mock(EventApi.class);
    private final TicketApi tickets = mock(TicketApi.class);
    private final ProductionCostProvider expenses = mock(ProductionCostProvider.class);
    private final ContractApi contracts = mock(ContractApi.class);
    private final SettlementBalance balance = new SettlementBalance(db.settlements, db.agreements, db.installments);
    private final CreateSettlementAgreementService createAgreement = new CreateSettlementAgreementService(db.agreements, contracts, events);
    private final VoidSettlementAgreementService voidAgreement = new VoidSettlementAgreementService(db.lookup, db.agreements, db.settlements);
    private final EventEconomics economics = new EventEconomics(tickets, expenses, db.plans, new InvoicedIncomeService(db.invoices));
    private final SettlementViews views = new SettlementViews(db.agreements, db.installments, events);
    private final CalculateSettlementService calculate = new CalculateSettlementService(db.lookup, db.settlements, events, economics, views);
    private final ApproveSettlementService approve = new ApproveSettlementService(db.lookup, balance, events, economics, views);
    private final GetSettlementService get = new GetSettlementService(db.lookup, views);
    private final VoidSettlementService voidSettlement = new VoidSettlementService(db.lookup, db.settlements, balance);
    private final CorrectSettlementService correct = new CorrectSettlementService(db.lookup, voidSettlement, voidAgreement, createAgreement, calculate);
    private final ScheduleDepositService deposit = new ScheduleDepositService(db.installments, contracts);
    private final PayInstallmentService pay = new PayInstallmentService(db.lookup, db.installments, balance);
    private final ArtistPaymentApiService artistPayments = new ArtistPaymentApiService(pay, db.installments);

    @BeforeEach
    void contrato() {
        concert(Instant.EPOCH);
        when(expenses.findAccounts(EVENT, PROMOTER)).thenReturn(Optional.empty());
        boxOffice("1100");
        contract(true, EVENT, "EUR");
    }

    @Test
    void acuerdo_copiaLosDatosDelContrato() {
        SettlementAgreement agreement = createAgreement.execute(versus());
        assertThat(agreement.getContractFee()).isEqualTo(euros("500"));
        assertThat(agreement.getArtist()).isEqualTo(new SettlementArtist("Banda", "X0000000T", "ES", true));
        assertThatThrownBy(() -> createAgreement.execute(versus())).isInstanceOf(SettlementAgreementAlreadyActiveException.class);
    }

    @Test
    void acuerdo_soloDeUnContratoFirmadoConConciertoYEnSuMoneda() {
        contract(false, EVENT, "EUR");
        assertThatThrownBy(() -> createAgreement.execute(versus())).isInstanceOf(LinkedContractNotEligibleException.class);
        contract(true, null, "EUR");
        assertThatThrownBy(() -> createAgreement.execute(versus())).isInstanceOf(LinkedContractNotEligibleException.class);
        contract(true, EVENT, "USD");
        assertThatThrownBy(() -> createAgreement.execute(versus())).isInstanceOf(FinanceCurrencyMismatchException.class);
    }

    @Test
    void calcular_descuentaLaComisionDeVentaYRecalculaElBorrador() {
        when(expenses.findAccounts(EVENT, PROMOTER)).thenReturn(Optional.of(new ProductionAccounts(List.of(
                new ProductionCost(CostSubcategory.TICKETING_COMMISSION, new BigDecimal("50"), true, true),
                new ProductionCost(CostSubcategory.PRODUCTION, new BigDecimal("300"), false, true)), null)));
        UUID agreement = createAgreement.execute(versus()).getId().value();
        Settlement draft = calculate.execute(agreement, PROMOTER, null).settlement();
        assertThat(draft.getBreakdown().netBoxOffice()).isEqualTo(euros("950"));
        assertThat(draft.artistPayable()).isEqualTo(euros("665"));
        boxOffice("2255");
        Settlement again = calculate.execute(agreement, PROMOTER, null).settlement();
        assertThat(again.getId()).isEqualTo(draft.getId());
        assertThat(again.artistPayable()).isEqualTo(euros("1400"));
    }

    @Test
    void calcular_sinSaberLaComisionDeVenta_laPide() {
        UUID agreement = createAgreement.execute(versus()).getId().value();
        assertThatThrownBy(() -> calculate.execute(agreement, PROMOTER, null)).isInstanceOf(TicketingCommissionMissingException.class);
        assertThat(db.settlementRows).isEmpty();
        assertThat(calculate.execute(agreement, PROMOTER, new BigDecimal("100")).settlement().artistPayable()).isEqualTo(euros("630"));

        boxOffice("0");
        assertThat(calculate.execute(agreement, PROMOTER, null).settlement().artistPayable()).isEqualTo(euros("500"));
    }

    @Test
    void calcular_noPideLaComisionSiNoCambiaLoQueCobraElArtista() {
        UUID fixed = createAgreement.execute(new CreateSettlementAgreementCommand(PROMOTER, CONTRACT, SettlementDealType.FLAT_FEE, new BigDecimal("500"),
                null, null, null)).getId().value();
        assertThat(calculate.execute(fixed, PROMOTER, null).settlement().artistPayable()).isEqualTo(euros("500"));
        voidAgreement.execute(fixed, PROMOTER);
        UUID withoutVat = createAgreement.execute(new CreateSettlementAgreementCommand(PROMOTER, CONTRACT, SettlementDealType.DOOR_SPLIT, null,
                new BigDecimal("70"), null, PercentageBase.BOX_OFFICE_WITHOUT_VAT)).getId().value();
        assertThat(calculate.execute(withoutVat, PROMOTER, null).settlement().artistPayable()).isEqualTo(euros("700"));
    }

    @Test
    void aprobar_dejaUnSoloPlazoConLoQueFalta() {
        pay(deposit("200", TODAY));
        UUID pending = deposit("100", TODAY.plusDays(15)).getId().value();
        Settlement settlement = approved();
        assertThat(settlement.getStatus()).isEqualTo(SettlementStatus.APPROVED);
        assertThat(settlement.getApprovedAt()).isNotNull();
        assertThat(db.installmentRows.get(new PaymentInstallmentId(pending)).getStatus()).isEqualTo(InstallmentStatus.CANCELLED);
        PaymentInstallment remaining = pending();
        assertThat(remaining.getAmount()).isEqualTo(euros("500"));
        assertThat(remaining.getDueDate()).isEqualTo(TODAY.plusDays(15));
        assertThat(remaining.getContractId().value()).isEqualTo(CONTRACT);
        assertThatThrownBy(() -> approve.execute(settlement.getId().value(), PROMOTER)).isInstanceOf(InvalidSettlementStatusTransitionException.class);

        pay(remaining);
        assertThat(get.execute(settlement.getId().value(), PROMOTER).settlement().getStatus()).isEqualTo(SettlementStatus.PAID);
        assertThatThrownBy(() -> voidSettlement.execute(settlement.getId().value(), PROMOTER)).isInstanceOf(InvalidSettlementStatusTransitionException.class);
        assertThatThrownBy(() -> calculate(settlement.getAgreementId().value())).isInstanceOf(InvalidSettlementStatusTransitionException.class);
    }

    @Test
    void aprobar_siLosAnticiposYaLaCubren_quedaPagada() {
        pay(deposit("800", TODAY));
        assertThat(approved().getStatus()).isEqualTo(SettlementStatus.PAID);
        assertThat(db.installmentRows).hasSize(1);
    }

    @Test
    void aprobar_soloCuandoYaNoSeVendenEntradas() {
        concert(Instant.now().plusSeconds(3600));
        UUID draft = calculate(createAgreement.execute(versus()).getId().value()).settlement().getId().value();
        assertThatThrownBy(() -> approve.execute(draft, PROMOTER)).isInstanceOf(SettlementBeforeEventException.class);
        assertThat(db.installmentRows).isEmpty();
    }

    @Test
    void aprobar_siLaTaquillaHaCambiado_pideCalcularlaOtraVez() {
        UUID draft = calculate(createAgreement.execute(versus()).getId().value()).settlement().getId().value();
        boxOffice("1122");
        assertThatThrownBy(() -> approve.execute(draft, PROMOTER)).isInstanceOf(SettlementOutdatedException.class);
        assertThat(db.installmentRows).isEmpty();
    }

    @Test
    void anticiposMayoresQueLoQueLeToca_dejanSaldoAFavor() {
        pay(deposit("800", TODAY));
        SettlementDetails details = get.execute(approved().getId().value(), PROMOTER);
        assertThat(details.paid()).isEqualTo(euros("800"));
        assertThat(details.overpaid()).isEqualTo(euros("100"));
        assertThat(new ListSettlementsService(db.settlements, views).execute(PROMOTER, PageQuery.of(0, 20)).content())
                .singleElement().satisfies(listed -> assertThat(listed.overpaid()).isEqualTo(euros("100")));
    }

    @Test
    void anular_recuperaLosPlazosQueHabiaAntes() {
        PaymentInstallment first = deposit("100", TODAY.plusDays(5));
        PaymentInstallment second = deposit("400", TODAY.plusDays(15));
        PaymentInstallment cancelledByHand = deposit("50", TODAY);
        new CancelInstallmentService(db.lookup, db.installments).execute(cancelledByHand.getId().value(), PROMOTER);
        Settlement settlement = approved();
        assertThat(pending().getAmount()).isEqualTo(euros("700"));

        voidSettlement.execute(settlement.getId().value(), PROMOTER);
        assertThat(db.installmentRows.values().stream().filter(PaymentInstallment::isPending)).containsExactly(first, second);
        assertThat(first.getReplacedBy()).isNull();
        assertThat(cancelledByHand.getStatus()).isEqualTo(InstallmentStatus.CANCELLED);
        assertThatThrownBy(cancelledByHand::restore).isInstanceOf(InvalidInstallmentStatusTransitionException.class);
        assertThatThrownBy(first::restore).isInstanceOf(InvalidInstallmentStatusTransitionException.class);
    }

    @Test
    void corregir_sustituyeLaAprobadaPorUnBorradorConLosDatosNuevos() {
        PaymentInstallment before = deposit("500", TODAY.plusDays(5));
        Settlement wrong = approved();
        SettlementDetails corrected = correct.execute(correction(wrong, "60"));
        assertThat(wrong.getStatus()).isEqualTo(SettlementStatus.VOIDED);
        assertThat(get.execute(wrong.getId().value(), PROMOTER).agreement().getStatus()).isEqualTo(SettlementAgreementStatus.VOIDED);
        assertThat(corrected.settlement().getStatus()).isEqualTo(SettlementStatus.DRAFT);
        assertThat(corrected.settlement().artistPayable()).isEqualTo(euros("600"));
        assertThat(corrected.agreement().getStatus()).isEqualTo(SettlementAgreementStatus.ACTIVE);
        assertThat(before.isPending()).isTrue();
    }

    @Test
    void corregir_tambienUnaAnulada_peroNoUnaPagadaNiYaCorregida() {
        Settlement voided = approved();
        voidSettlement.execute(voided.getId().value(), PROMOTER);
        Settlement corrected = correct.execute(correction(voided, "50")).settlement();
        assertThat(corrected.artistPayable()).isEqualTo(euros("500"));
        assertThatThrownBy(() -> correct.execute(correction(voided, "50"))).isInstanceOf(InvalidSettlementStatusTransitionException.class);

        approve.execute(corrected.getId().value(), PROMOTER);
        pay(pending());
        assertThatThrownBy(() -> correct.execute(correction(corrected, "50"))).isInstanceOf(InvalidSettlementStatusTransitionException.class);
    }

    @Test
    void anular_cancelaElSaldoYPermiteCalcularOtra() {
        Settlement settlement = approved();
        assertThatThrownBy(() -> voidAgreement.execute(settlement.getAgreementId().value(), PROMOTER)).isInstanceOf(InvalidSettlementStatusTransitionException.class);
        voidSettlement.execute(settlement.getId().value(), PROMOTER);
        assertThat(db.installmentRows.values()).extracting(PaymentInstallment::getStatus).containsExactly(InstallmentStatus.CANCELLED);
        assertThatThrownBy(() -> voidSettlement.execute(settlement.getId().value(), PROMOTER)).isInstanceOf(InvalidSettlementStatusTransitionException.class);
        assertThat(calculate(settlement.getAgreementId().value()).settlement().getId()).isNotEqualTo(settlement.getId());
        assertThat(new ListSettlementsService(db.settlements, views).execute(PROMOTER, PageQuery.of(0, 20)).content())
                .hasSize(2).allMatch(details -> details.agreement() != null);
    }

    @Test
    void anularElAcuerdo_anulaSuBorrador() {
        UUID agreement = createAgreement.execute(versus()).getId().value();
        Settlement draft = calculate(agreement).settlement();
        voidAgreement.execute(agreement, PROMOTER);
        assertThat(draft.getStatus()).isEqualTo(SettlementStatus.VOIDED);
        assertThatThrownBy(() -> voidAgreement.execute(agreement, PROMOTER)).isInstanceOf(InvalidSettlementStatusTransitionException.class);
        assertThatThrownBy(() -> calculate(agreement)).isInstanceOf(InvalidSettlementStatusTransitionException.class);
        assertThatThrownBy(() -> calculate.execute(agreement, UUID.randomUUID(), null)).isInstanceOf(SettlementAgreementNotFoundException.class);
        assertThatThrownBy(() -> get.execute(draft.getId().value(), UUID.randomUUID())).isInstanceOf(SettlementNotFoundException.class);
    }

    @Test
    void plazo_sePagaUnaVezYNuncaEnElFuturo() {
        PaymentInstallment installment = deposit("100.10", TODAY);
        assertThatThrownBy(() -> pay.execute(payment(installment, TODAY.plusDays(1)))).isInstanceOf(InvalidInstallmentException.class);
        assertThat(pay(installment).getWithholding().netAmount()).isEqualTo(euros("85.08"));
        assertThatThrownBy(() -> pay(installment)).isInstanceOf(InvalidInstallmentStatusTransitionException.class);
        CancelInstallmentService cancel = new CancelInstallmentService(db.lookup, db.installments);
        assertThatThrownBy(() -> cancel.execute(installment.getId().value(), PROMOTER)).isInstanceOf(InvalidInstallmentStatusTransitionException.class);
        PaymentInstallment other = deposit("10", TODAY);
        cancel.execute(other.getId().value(), PROMOTER);
        assertThatThrownBy(() -> cancel.execute(other.getId().value(), PROMOTER)).isInstanceOf(InvalidInstallmentStatusTransitionException.class);
        assertThatThrownBy(() -> cancel.execute(other.getId().value(), UUID.randomUUID())).isInstanceOf(PaymentInstallmentNotFoundException.class);
        assertThat(new ListContractInstallmentsService(db.installments).execute(CONTRACT, PROMOTER, PageQuery.of(0, 20)).total()).isEqualTo(2);
    }

    @Test
    void anticipo_mayorQueCeroYEnLaMonedaDelContrato() {
        assertThatThrownBy(() -> deposit("0", TODAY)).isInstanceOf(InvalidInstallmentException.class);
        assertThatThrownBy(() -> deposit.execute(new ScheduleDepositCommand(PROMOTER, CONTRACT, BigDecimal.TEN, "USD", TODAY, null)))
                .isInstanceOf(FinanceCurrencyMismatchException.class);
    }

    @Test
    void elRestoDelCache_seAnotaYSePagaDeUnaVez() {
        Settlement settlement = approved();
        PaymentInstallment balanceDue = pending();
        ArtistPayment payment = new ArtistPayment(TODAY, "Transferencia", WithholdingKind.IRPF_DOMESTIC, null);
        artistPayments.payRemainingFee(CONTRACT, null, PROMOTER, euros("100"), payment);
        assertThat(settlement.getStatus()).isEqualTo(SettlementStatus.APPROVED);
        artistPayments.payInstallment(balanceDue.getId().value(), PROMOTER, payment);
        assertThat(settlement.getStatus()).isEqualTo(SettlementStatus.PAID);
        assertThat(db.installmentRows.values()).allMatch(installment -> installment.getStatus() == InstallmentStatus.PAID);
        artistPayments.payRemainingFee(CONTRACT, settlement.getId().value(), PROMOTER, euros("1"), payment);
        assertThat(db.installments.findBySettlement(settlement.getId())).hasSize(2);
    }

    @Test
    void retencion_calculadaSinGuardarNada() {
        assertThat(new CalculateWithholdingService().execute(new CalculateWithholdingQuery(new BigDecimal("1000"), null, WithholdingKind.IRNR_NON_RESIDENT, null, null))
                .withheldAmount()).isEqualTo(euros("240"));
    }

    private static CorrectSettlementCommand correction(Settlement wrong, String percentage) {
        return new CorrectSettlementCommand(PROMOTER, wrong.getId().value(), SettlementDealType.VERSUS, new BigDecimal("500"), new BigDecimal(percentage),
                null, null, BigDecimal.ZERO);
    }

    private void concert(Instant date) {
        EventView event = FinanceFixtures.event(EVENT, PROMOTER, "20", "EUR", date);
        when(events.getOwned(EVENT, PROMOTER)).thenReturn(event);
        when(events.findAll(Set.of(EVENT))).thenReturn(Map.of(EVENT, event));
    }

    /** Sin comisión de venta: se dice, no se supone. */
    private SettlementDetails calculate(UUID agreement) {
        return calculate.execute(agreement, PROMOTER, BigDecimal.ZERO);
    }

    private Settlement approved() {
        UUID agreement = createAgreement.execute(versus()).getId().value();
        return approve.execute(calculate(agreement).settlement().getId().value(), PROMOTER).settlement();
    }

    private PaymentInstallment pending() {
        return db.installmentRows.values().stream().filter(PaymentInstallment::isPending).findFirst().orElseThrow();
    }

    private PaymentInstallment deposit(String amount, LocalDate dueDate) {
        return deposit.execute(new ScheduleDepositCommand(PROMOTER, CONTRACT, new BigDecimal(amount), null, dueDate, "Al firmar"));
    }

    private PaymentInstallment pay(PaymentInstallment installment) {
        return pay.execute(payment(installment, TODAY));
    }

    private static PayInstallmentCommand payment(PaymentInstallment installment, LocalDate date) {
        return new PayInstallmentCommand(installment.getId().value(), PROMOTER, date, "Transferencia", WithholdingKind.IRPF_DOMESTIC, null, null);
    }

    private void contract(boolean signed, UUID event, String currency) {
        when(contracts.getOwned(CONTRACT, PROMOTER)).thenReturn(new ContractView(CONTRACT, signed, event, new BigDecimal("500"), currency,
                new ContractView.Artist("Banda", "X0000000T", "ES", true)));
    }

    private void boxOffice(String gross) {
        when(tickets.getSales(List.of(EVENT))).thenReturn(Map.of(EVENT, new TicketSalesView(50, new BigDecimal(gross), 0, 0)));
    }

    /** Lo que sea mayor: 500 € o el 70 % de la taquilla neta. */
    private static CreateSettlementAgreementCommand versus() {
        return new CreateSettlementAgreementCommand(PROMOTER, CONTRACT, SettlementDealType.VERSUS, new BigDecimal("500"), new BigDecimal("70"), null, null);
    }

    private static Money euros(String amount) {
        return Money.of(new BigDecimal(amount), "EUR");
    }
}
