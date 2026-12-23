package com.gresk.modules.finance.infrastructure.adapter.pdf;

import com.gresk.modules.finance.domain.model.Invoice;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceLine;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceParty;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceTax;
import com.gresk.modules.finance.domain.model.valueobject.Rectification;
import com.gresk.modules.finance.domain.port.out.InvoicePdfPort;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** El PDF de una factura, con lo que pide el RD 1619/2012, art. 6. Todos los datos salen de la factura guardada. */
@Component
public class InvoicePdfRenderer implements InvoicePdfPort {

    private static final Font TITLE = new Font(Font.HELVETICA, 18, Font.BOLD, Color.BLACK);
    private static final Font STRONG = new Font(Font.HELVETICA, 10, Font.BOLD, Color.BLACK);
    private static final Font NORMAL = new Font(Font.HELVETICA, 10, Font.NORMAL, Color.BLACK);
    private static final Color HEADER = new Color(230, 230, 230);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    public byte[] render(Invoice invoice) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (Document document = new Document(PageSize.A4, 50, 50, 60, 60)) {
            PdfWriter.getInstance(document, out);
            document.open();
            header(document, invoice);
            parties(document, invoice);
            lines(document, invoice);
            taxes(document, invoice);
            total(document, invoice);
        }
        return out.toByteArray();
    }

    private static void header(Document document, Invoice invoice) {
        Rectification rectification = invoice.getRectification();
        document.add(new Paragraph(rectification == null ? "FACTURA" : "FACTURA RECTIFICATIVA", TITLE));
        document.add(new Paragraph("Número: " + invoice.getNumber(), STRONG));
        document.add(new Paragraph("Fecha de expedición: " + date(invoice.getIssueDate()), NORMAL));
        if (rectification == null) {
            document.add(new Paragraph("Vencimiento: " + date(invoice.getDueDate()), NORMAL));
            return;
        }
        document.add(new Paragraph("Rectifica la factura " + rectification.invoiceNumber() + " del " + date(rectification.issueDate()), NORMAL));
        document.add(new Paragraph("Motivo: " + rectification.reason(), NORMAL));
    }

    private static void parties(Document document, Invoice invoice) {
        PdfPTable table = table(1, 1);
        header(table, "Emisor", "Cliente");
        table.addCell(cell(describe(invoice.getIssuer()), NORMAL, Element.ALIGN_LEFT));
        table.addCell(cell(describe(invoice.getRecipient()), NORMAL, Element.ALIGN_LEFT));
        document.add(table);
    }

    private static String describe(InvoiceParty party) {
        String taxId = party.taxId() == null ? null : "NIF: " + party.taxId();
        return Stream.of(party.name(), taxId, party.address(), party.country(), party.email()).filter(text -> text != null && !text.isBlank())
                .collect(Collectors.joining("\n"));
    }

    private static void lines(Document document, Invoice invoice) {
        PdfPTable table = table(4, 1, 2, 1, 2);
        header(table, "Concepto", "Cant.", "Precio sin IVA", "IVA", "Importe sin IVA");
        for (InvoiceLine line : invoice.getLines()) {
            table.addCell(cell(line.description(), NORMAL, Element.ALIGN_LEFT));
            row(table, String.valueOf(line.quantity()), money(line.unitPrice().amount(), invoice), rate(line.taxRatePercentage()), money(line.subtotal(), invoice));
        }
        document.add(table);
    }

    private static void taxes(Document document, Invoice invoice) {
        PdfPTable table = table(1, 1, 1);
        header(table, "Tipo de IVA", "Base imponible", "Cuota");
        for (InvoiceTax tax : invoice.taxes()) {
            row(table, rate(tax.ratePercentage()), money(tax.base(), invoice), money(tax.amount(), invoice));
        }
        document.add(table);
    }

    private static void total(Document document, Invoice invoice) {
        Paragraph total = new Paragraph("Base imponible: " + money(invoice.getSubtotal(), invoice) + "\nIVA: " + money(invoice.getTaxAmount(), invoice)
                + "\nTotal: " + money(invoice.getTotal(), invoice), STRONG);
        total.setAlignment(Element.ALIGN_RIGHT);
        document.add(total);
    }

    private static PdfPTable table(float... widths) {
        PdfPTable table = new PdfPTable(widths);
        table.setWidthPercentage(100);
        table.setSpacingBefore(16);
        return table;
    }

    private static void header(PdfPTable table, String... titles) {
        for (String title : titles) {
            PdfPCell cell = cell(title, STRONG, Element.ALIGN_LEFT);
            cell.setBackgroundColor(HEADER);
            table.addCell(cell);
        }
        table.setHeaderRows(1);
    }

    private static void row(PdfPTable table, String... values) {
        for (String value : values) table.addCell(cell(value, NORMAL, Element.ALIGN_RIGHT));
    }

    private static PdfPCell cell(String text, Font font, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(5);
        cell.setHorizontalAlignment(alignment);
        return cell;
    }

    private static String money(BigDecimal amount, Invoice invoice) {
        return String.format(Locale.of("es", "ES"), "%,.2f %s", amount, invoice.getCurrency());
    }

    private static String rate(BigDecimal percentage) {
        return percentage.stripTrailingZeros().toPlainString().replace('.', ',') + " %";
    }

    /** Las facturas antiguas podían no llevar fecha. */
    private static String date(LocalDate date) {
        return date == null ? "-" : DATE.format(date);
    }
}
