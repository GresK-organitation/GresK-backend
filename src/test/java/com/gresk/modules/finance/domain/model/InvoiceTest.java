package com.gresk.modules.finance.domain.model;

import com.gresk.modules.finance.domain.exception.InvalidInvoiceException;
import com.gresk.modules.finance.domain.exception.InvalidInvoiceStatusTransitionException;
import com.gresk.modules.finance.domain.exception.InvoiceAlreadyRectifiedException;
import com.gresk.modules.finance.domain.exception.InvoiceDateOutOfOrderException;
import com.gresk.modules.finance.domain.exception.InvoiceIssuerIncompleteException;
import com.gresk.modules.finance.domain.exception.InvoiceNotRectifiableException;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceLine;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceNumber;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceParty;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceSeries;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceTax;
import com.gresk.modules.finance.domain.model.valueobject.Rectification;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Money;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InvoiceTest {

    private static final InvoiceParty ISSUER = new InvoiceParty("Promotora SL", "B00000000", "Calle 2, Girona", "ES", "a@example.com");
    private static final InvoiceParty CLIENT = new InvoiceParty("Marca SA", "A00000000", "Calle 1, Girona", "ES", null);
    private static final LocalDate DATE = LocalDate.of(2026, 3, 1);
    private static final LocalDate DUE = LocalDate.of(2026, 3, 31);

    @ParameterizedTest(name = "{0} x {1} al {2} % = {3} + {4}")
    @CsvSource({
            "1, 100.00, 21,   100.00, 21.00, 121.00",
            "3, 33.33,  21,   99.99,  21.00, 120.99",
            "1, 10.05,  10,   10.05,  1.00,  11.05",
            "1, 10.15,  10,   10.15,  1.02,  11.17",
            "1, 0.10,   5,    0.10,   0.00,  0.10",
            "7, 14.99,  4,    104.93, 4.20,  109.13",
            "1, 99.99,  5.20, 99.99,  5.20,  105.19",
            "2, 50.00,  0,    100.00, 0.00,  100.00",
            "1, 0.00,   21,   0.00,   0.00,  0.00"})
    void cadaLinea_redondeaElIvaAlCentimoPar(int quantity, String price, BigDecimal rate, BigDecimal base, BigDecimal tax, BigDecimal total) {
        Invoice invoice = issue(line(quantity, price, rate.toString()));
        assertThat(invoice.getSubtotal()).isEqualTo(base);
        assertThat(invoice.getTaxAmount()).isEqualTo(tax);
        assertThat(invoice.getTotal()).isEqualTo(total);
    }

    @Test
    void losTotales_sonLaSumaDeLasLineasYDeLosTiposDeIva() {
        Invoice invoice = issue(line(3, "33.33", "21"), line(1, "10.05", "10"), line(1, "0.33", "21.00"), line(2, "4.99", "0"));
        assertThat(invoice.getTotal()).isEqualTo(sum(invoice.getLines().stream().map(InvoiceLine::total).toList()))
                .isEqualTo(invoice.getSubtotal().add(invoice.getTaxAmount()));
        assertThat(invoice.taxes()).containsExactly(tax("21", "100.32", "21.07"), tax("10", "10.05", "1.00"), tax("0", "9.98", "0.00"));
        assertThat(sum(invoice.taxes().stream().map(InvoiceTax::base).toList())).isEqualTo(invoice.getSubtotal());
        assertThat(sum(invoice.taxes().stream().map(InvoiceTax::amount).toList())).isEqualTo(invoice.getTaxAmount());
    }

    @Test
    void rectificar_dejaLaSumaACeroConLaMismaFactura() {
        Invoice invoice = issue(line(3, "33.33", "21"), line(1, "10.05", "10"));
        BigDecimal total = invoice.getTotal();
        Invoice rectifying = invoice.rectify(new InvoiceNumber(InvoiceSeries.RECTIFYING, 2026, 4), ISSUER, DUE, "Cancelado");
        assertThat(rectifying.getTotal()).isEqualTo(total.negate());
        assertThat(rectifying.getTaxAmount()).isEqualTo(invoice.getTaxAmount().negate());
        assertThat(rectifying.getNumber()).isEqualTo("RECT-2026-004");
        assertThat(rectifying.getRectification()).isEqualTo(new Rectification(invoice.getId(), "INV-2026-007", DATE, "Cancelado"));
        assertThat(rectifying.getRecipient()).isEqualTo(CLIENT);
        assertThat(invoice.getTotal()).isEqualTo(total);
    }

    @Test
    void rectificarUnaSinCobrar_noDejaNadaPendienteEnNinguna() {
        Invoice invoice = issue(line(1, "10", "21"));
        Invoice rectifying = rectify(invoice);
        assertThat(invoice.getStatus()).isEqualTo(InvoiceStatus.CANCELLED);
        assertThat(rectifying.getStatus()).isEqualTo(InvoiceStatus.CANCELLED);
        assertThatThrownBy(invoice::markPaid).isInstanceOf(InvalidInvoiceStatusTransitionException.class);
        assertThatThrownBy(() -> rectify(invoice)).isInstanceOf(InvoiceAlreadyRectifiedException.class);
    }

    @Test
    void rectificarUnaCobrada_dejaPendienteDevolverElDinero() {
        Invoice invoice = issue(line(1, "10", "21"));
        invoice.markPaid();
        Invoice rectifying = rectify(invoice);
        assertThat(invoice.getStatus()).isEqualTo(InvoiceStatus.PAID);
        assertThat(rectifying.getStatus()).isEqualTo(InvoiceStatus.ISSUED);
        rectifying.markPaid();
        assertThat(rectifying.getStatus()).isEqualTo(InvoiceStatus.PAID);
        assertThatThrownBy(() -> rectify(rectifying)).isInstanceOf(InvoiceNotRectifiableException.class);
    }

    @Test
    void cobrar_soloUnaVez() {
        Invoice invoice = issue(line(1, "10", "21"));
        invoice.markPaid();
        assertThatThrownBy(invoice::markPaid).isInstanceOf(InvalidInvoiceStatusTransitionException.class);
    }

    @Test
    void sinIdentificarALasPartes_noSeEmite() {
        assertThatThrownBy(() -> issue(new InvoiceParty("Promotora SL", " ", "Calle", "ES", null), CLIENT, DUE, List.of(line(1, "1", "21"))))
                .isInstanceOf(InvoiceIssuerIncompleteException.class);
        assertThatThrownBy(() -> issue(ISSUER, new InvoiceParty("Marca", null, "Calle", "ES", null), DUE, List.of(line(1, "1", "21"))))
                .isInstanceOf(InvalidInvoiceException.class);
    }

    @Test
    void datosQueNoCuadran_seRechazan() {
        assertThatThrownBy(() -> issue()).isInstanceOf(InvalidInvoiceException.class);
        assertThatThrownBy(() -> issue(line(-1, "1", "21"))).isInstanceOf(InvalidInvoiceException.class);
        assertThatThrownBy(() -> issue(ISSUER, CLIENT, DATE.minusDays(1), List.of(line(1, "1", "21")))).isInstanceOf(InvalidInvoiceException.class);
        assertThatThrownBy(() -> issue(line(2, "9999999999", "21"))).isInstanceOf(InvalidInvoiceException.class);
        assertThatThrownBy(() -> line(0, "1", "21")).isInstanceOf(InvalidInvoiceException.class);
        assertThatThrownBy(() -> line(1, "1", "100.01")).isInstanceOf(InvalidInvoiceException.class);
        assertThatThrownBy(() -> line(1, "1", "-1")).isInstanceOf(InvalidInvoiceException.class);
        assertThatThrownBy(() -> new InvoiceLine(" ", 1, Money.zero("EUR"), BigDecimal.TEN)).isInstanceOf(InvalidInvoiceException.class);
        assertThatThrownBy(() -> new InvoiceLine("X", 1, null, BigDecimal.TEN)).isInstanceOf(InvalidInvoiceException.class);
    }

    @Test
    void elContador_vaSeguidoYEnOrdenDeFecha() {
        InvoiceCounter counter = new InvoiceCounter(PromoterId.of(UUID.randomUUID()), InvoiceSeries.SALES, 2026, 998, null);
        assertThat(counter.next(DATE)).hasToString("INV-2026-999");
        assertThat(counter.next(DATE)).hasToString("INV-2026-1000");
        assertThatThrownBy(() -> counter.next(DATE.minusDays(1))).isInstanceOf(InvoiceDateOutOfOrderException.class).hasMessageContaining("2026-03-01");
        assertThat(counter.getLastNumber()).isEqualTo(1000);
    }

    private static Invoice rectify(Invoice invoice) {
        return invoice.rectify(new InvoiceNumber(InvoiceSeries.RECTIFYING, 2026, 1), ISSUER, DUE, "Cancelado");
    }

    private static Invoice issue(InvoiceLine... lines) {
        return issue(ISSUER, CLIENT, DUE, List.of(lines));
    }

    private static Invoice issue(InvoiceParty issuer, InvoiceParty client, LocalDate due, List<InvoiceLine> lines) {
        return Invoice.issue(PromoterId.of(UUID.randomUUID()), new EventId(UUID.randomUUID()), new InvoiceNumber(InvoiceSeries.SALES, 2026, 7), issuer, client,
                "EUR", lines, DATE, due);
    }

    private static InvoiceLine line(int quantity, String price, String rate) {
        return new InvoiceLine("Patrocinio", quantity, Money.of(new BigDecimal(price), "EUR"), new BigDecimal(rate));
    }

    private static InvoiceTax tax(String rate, String base, String amount) {
        return new InvoiceTax(new BigDecimal(rate), new BigDecimal(base), new BigDecimal(amount));
    }

    private static BigDecimal sum(List<BigDecimal> amounts) {
        return amounts.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
