package com.gresk.modules.contract.infrastructure.adapter.pdf;

import com.gresk.modules.contract.domain.model.valueobject.ContractLayout;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.draw.LineSeparator;

import java.awt.Color;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

/** Las piezas de la hoja: logo, título, apartados, tablas, firmas y pie. No sabe nada de contratos, salvo su aspecto. */
final class ContractPdfLayout implements AutoCloseable {

    /** Lo que ocupan un título de cláusula y unas líneas. */
    private static final float MIN_CLAUSE_HEIGHT = 70;
    private static final Font LABEL = new Font(Font.HELVETICA, 10, Font.BOLD, Color.BLACK);
    private static final Font NORMAL = new Font(Font.HELVETICA, 10, Font.NORMAL, Color.BLACK);
    private static final Font SMALL = new Font(Font.HELVETICA, 8, Font.NORMAL, Color.DARK_GRAY);

    private final Document document = new Document(PageSize.A4, 50, 50, 50, 70);
    private final ContractLayout layout;
    private final Color accent;
    private final PdfWriter writer;

    ContractPdfLayout(OutputStream out, ContractLayout layout) {
        this.layout = layout;
        this.accent = Color.decode(layout.accentColor());
        this.writer = PdfWriter.getInstance(document, out);
        writer.setPageEvent(new Footer(layout));
        document.open();
    }

    @Override
    public void close() {
        if (document.isOpen()) document.close();
    }

    /** @param content PNG o JPG */
    void logo(byte[] content) throws IOException {
        Image image = Image.getInstance(content);
        float height = switch (layout.logoSize()) {
            case SMALL -> 32;
            case MEDIUM -> 52;
            case LARGE -> 80;
        };
        image.scaleToFit(height * 4, height);
        image.setAlignment(switch (layout.logoPosition()) {
            case CENTER -> Image.MIDDLE;
            case RIGHT -> Image.RIGHT;
            case LEFT, NONE -> Image.LEFT;
        });
        document.add(image);
    }

    void header(String title, String detail) {
        Paragraph heading = new Paragraph(title, new Font(Font.HELVETICA, 18, Font.BOLD, accent));
        heading.setAlignment(Element.ALIGN_CENTER);
        heading.setSpacingBefore(10);
        document.add(heading);
        Paragraph below = new Paragraph(detail, SMALL);
        below.setAlignment(Element.ALIGN_CENTER);
        document.add(below);
    }

    void intro(String text) {
        Paragraph intro = new Paragraph(text, NORMAL);
        intro.setSpacingBefore(10);
        document.add(intro);
    }

    void section(String title) {
        Paragraph heading = new Paragraph(title, new Font(Font.HELVETICA, 11, Font.BOLD, accent));
        heading.setSpacingBefore(14);
        document.add(heading);
        LineSeparator line = new LineSeparator();
        line.setLineColor(accent);
        document.add(line);
    }

    void text(String text) {
        document.add(new Paragraph(text, NORMAL));
    }

    void strong(String text) {
        document.add(new Paragraph(text, LABEL));
    }

    /** Dos casillas, una al lado de la otra, cada una con su título. */
    void sideBySide(String leftTitle, String left, String rightTitle, String right) {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setSpacingBefore(8);
        table.addCell(box(leftTitle, left));
        table.addCell(box(rightTitle, right));
        document.add(table);
    }

    void table(float[] widths, List<String> headers, List<List<String>> rows) {
        PdfPTable table = new PdfPTable(widths.length);
        table.setWidthPercentage(100);
        table.setWidths(widths);
        table.setSpacingBefore(6);
        headers.forEach(header -> table.addCell(cell(header, LABEL)));
        rows.forEach(row -> row.forEach(value -> table.addCell(cell(value, NORMAL))));
        document.add(table);
    }

    /** Un título no se queda solo al pie: si no caben él y unas líneas, se pasa de página. */
    void clause(String title, String text) {
        if (writer.getVerticalPosition(true) - document.bottom() < MIN_CLAUSE_HEIGHT) document.newPage();
        Paragraph heading = new Paragraph(title, LABEL);
        heading.setSpacingBefore(8);
        document.add(heading);
        document.add(new Paragraph(text, NORMAL));
    }

    /** El lugar y la fecha van en la misma tabla: así nunca se separan de las casillas de firma. */
    void signatures(String placeAndDate, String left, String right) {
        PdfPCell place = new PdfPCell(new Phrase(placeAndDate, NORMAL));
        place.setColspan(2);
        place.setBorder(Rectangle.NO_BORDER);
        place.setPaddingBottom(10);
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setSpacingBefore(20);
        table.setKeepTogether(true);
        table.addCell(place);
        table.addCell(signature(left));
        table.addCell(signature(right));
        document.add(table);
    }

    private static PdfPCell signature(String label) {
        PdfPCell cell = new PdfPCell(new Phrase(label, SMALL));
        cell.setFixedHeight(70);
        cell.setPadding(6);
        return cell;
    }

    private static PdfPCell box(String title, String text) {
        PdfPCell cell = new PdfPCell();
        cell.setPadding(6);
        cell.addElement(new Paragraph(title, LABEL));
        cell.addElement(new Paragraph(text, NORMAL));
        return cell;
    }

    private static PdfPCell cell(String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(4);
        cell.setBorderWidth(0.5f);
        return cell;
    }

    /** Pie de cada página: el texto de la promotora y, si se quiere, el número de página. */
    private static final class Footer extends PdfPageEventHelper {

        private final ContractLayout layout;

        private Footer(ContractLayout layout) {
            this.layout = layout;
        }

        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            PdfContentByte canvas = writer.getDirectContent();
            if (layout.footer() != null) {
                ColumnText column = new ColumnText(canvas);
                column.setSimpleColumn(new Phrase(layout.footer(), SMALL), document.left(), 24, document.right(), 58, 10, Element.ALIGN_CENTER);
                column.go();
            }
            if (layout.pageNumbers()) {
                ColumnText.showTextAligned(canvas, Element.ALIGN_RIGHT, new Phrase("Página " + writer.getPageNumber(), SMALL),
                        document.right(), 18, 0);
            }
        }
    }
}
