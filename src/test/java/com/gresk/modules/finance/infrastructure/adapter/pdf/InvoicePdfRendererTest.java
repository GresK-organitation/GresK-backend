package com.gresk.modules.finance.infrastructure.adapter.pdf;

import com.gresk.modules.finance.domain.model.Invoice;
import com.gresk.modules.finance.domain.model.InvoiceId;
import com.gresk.modules.finance.domain.model.InvoiceStatus;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceLine;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceNumber;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceParty;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceSeries;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Money;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class InvoicePdfRendererTest {

    private static final InvoiceParty ISSUER = new InvoiceParty("Promotora SL", "B00000000", "Calle 2, Girona", "ES", null);
    private static final InvoiceParty CLIENT = new InvoiceParty("Marca SA", "A00000000", "Calle 1, Girona", "ES", null);
    private static final LocalDate DATE = LocalDate.of(2026, 3, 1);

    private final InvoicePdfRenderer renderer = new InvoicePdfRenderer();

    @Test
    void llevaTodoLoQuePideLaNorma() throws IOException {
        assertThat(text(invoice())).contains("FACTURA", "INV-2026-007", "01/03/2026", "Promotora SL", "NIF: B00000000", "Calle 2, Girona", "Marca SA",
                "NIF: A00000000", "Patrocinio", "1.000,00 EUR", "21 %", "210,00 EUR", "10 %", "5,00 EUR", "1.265,00 EUR").doesNotContain("RECTIFICATIVA");
    }

    @Test
    void laRectificativa_diceCualCorrigeYPorQue() throws IOException {
        Invoice rectifying = invoice().rectify(new InvoiceNumber(InvoiceSeries.RECTIFYING, 2026, 1), ISSUER, DATE.plusDays(1), "Patrocinio cancelado");
        assertThat(text(rectifying)).contains("FACTURA RECTIFICATIVA", "RECT-2026-001", "INV-2026-007", "Patrocinio cancelado", "-1.265,00 EUR");
    }

    @Test
    void lasAntiguas_sinEmisorNiFechas_tambienSePuedenDescargar() throws IOException {
        InvoiceParty unknown = new InvoiceParty(null, null, null, null, null);
        Invoice old = Invoice.reconstitute(InvoiceId.generate(), PromoterId.of(UUID.randomUUID()), new EventId(UUID.randomUUID()), "INV-2026-001", unknown, CLIENT,
                "EUR", List.of(), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, null, null, null, InvoiceStatus.ISSUED);
        assertThat(text(old)).contains("INV-2026-001", "Marca SA");
    }

    private static Invoice invoice() {
        return Invoice.issue(PromoterId.of(UUID.randomUUID()), new EventId(UUID.randomUUID()), new InvoiceNumber(InvoiceSeries.SALES, 2026, 7), ISSUER, CLIENT,
                "EUR", List.of(line("Patrocinio", "1000", "21"), line("Catering", "50", "10")), DATE, DATE.plusDays(30));
    }

    private static InvoiceLine line(String description, String price, String rate) {
        return new InvoiceLine(description, 1, Money.of(new BigDecimal(price), "EUR"), new BigDecimal(rate));
    }

    private String text(Invoice invoice) throws IOException {
        try (PdfReader reader = new PdfReader(renderer.render(invoice))) {
            return new PdfTextExtractor(reader).getTextFromPage(1);
        }
    }
}
