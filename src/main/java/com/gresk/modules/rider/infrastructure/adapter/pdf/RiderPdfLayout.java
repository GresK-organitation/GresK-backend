package com.gresk.modules.rider.infrastructure.adapter.pdf;

import com.gresk.modules.rider.domain.model.valueobject.StageElement;
import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfTemplate;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.draw.LineSeparator;

import java.awt.Color;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;
import java.util.function.Function;

/** Las piezas de la hoja: título, apartados, tablas y plano del escenario. No sabe nada de riders. */
final class RiderPdfLayout implements AutoCloseable {

    private static final Font TITLE = new Font(Font.HELVETICA, 20, Font.BOLD, Color.BLACK);
    private static final Font HEADING = new Font(Font.HELVETICA, 13, Font.BOLD, new Color(30, 80, 160));
    private static final Font LABEL = new Font(Font.HELVETICA, 10, Font.BOLD, Color.BLACK);
    private static final Font NORMAL = new Font(Font.HELVETICA, 10, Font.NORMAL, Color.BLACK);
    private static final Font SMALL = new Font(Font.HELVETICA, 8, Font.NORMAL, Color.DARK_GRAY);
    private static final Color TABLE_HEADER = new Color(220, 230, 245);

    enum Style { NORMAL, SMALL, STRONG }

    private final Document document = new Document(PageSize.A4, 40, 40, 50, 50);
    private final PdfWriter writer;

    RiderPdfLayout(OutputStream out) {
        this.writer = PdfWriter.getInstance(document, out);
        document.open();
    }

    @Override
    public void close() {
        if (document.isOpen()) document.close();
    }

    /** @param content PNG o JPG */
    void logo(byte[] content) throws IOException {
        Image image = Image.getInstance(content);
        image.scaleToFit(160, 40);
        image.setAlignment(Image.MIDDLE);
        document.add(image);
    }

    void header(String title, String subtitle, String detail) {
        centered(title, TITLE);
        centered(subtitle, HEADING);
        centered(detail, SMALL);
        document.add(Chunk.NEWLINE);
        document.add(new LineSeparator());
        document.add(Chunk.NEWLINE);
    }

    void section(String title) {
        document.add(Chunk.NEWLINE);
        document.add(new Paragraph(title, HEADING));
        document.add(new LineSeparator());
        document.add(Chunk.NEWLINE);
    }

    void subsection(String title) {
        Paragraph paragraph = new Paragraph(title, LABEL);
        paragraph.setSpacingBefore(10);
        paragraph.setSpacingAfter(4);
        document.add(paragraph);
    }

    void text(String text) {
        document.add(new Paragraph(text, NORMAL));
    }

    /** Un texto pequeño para lo que falta. */
    void hint(String text) {
        document.add(new Paragraph(text, SMALL));
    }

    /**
     * La cabecera se repite si la tabla sigue en otra página.
     *
     * @param styles el de cada columna
     */
    void table(int widthPercent, float[] widths, List<String> headers, List<Style> styles, List<List<String>> rows) {
        PdfPTable table = new PdfPTable(widths.length);
        table.setWidthPercentage(widthPercent);
        table.setWidths(widths);
        for (String header : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(header, LABEL));
            cell.setBackgroundColor(TABLE_HEADER);
            cell.setPadding(4);
            table.addCell(cell);
        }
        table.setHeaderRows(1);
        for (List<String> row : rows) {
            for (int column = 0; column < row.size(); column++) {
                PdfPCell cell = new PdfPCell(new Phrase(row.get(column), font(styles.get(column))));
                cell.setPadding(4);
                cell.setBorderWidth(0.5f);
                table.addCell(cell);
            }
        }
        document.add(table);
    }

    /** Plano visto desde arriba, con el público arriba, como en el editor. */
    void stagePlot(List<StageElement> elements, Function<StageElement, String> label) {
        float width = document.right() - document.left();
        float height = width / 2;
        centered("PÚBLICO", SMALL);
        // Se dibuja en una plantilla que entra como imagen: así fluye con el texto y salta de página sola
        PdfTemplate canvas = writer.getDirectContent().createTemplate(width, height);
        canvas.setLineWidth(1);
        canvas.rectangle(0.5f, 0.5f, width - 1, height - 1);
        canvas.stroke();
        BaseFont font = NORMAL.getCalculatedBaseFont(false);
        for (StageElement element : elements) {
            String text = label.apply(element);
            float boxWidth = Math.max(46, font.getWidthPoint(text, 8) + 10);
            float x = within(element.xPercent().floatValue() / 100 * width - boxWidth / 2, width - boxWidth - 2);
            float y = within(height - element.yPercent().floatValue() / 100 * height - 9, height - 20);
            canvas.setColorFill(Color.BLACK);
            canvas.rectangle(x, y, boxWidth, 18);
            canvas.fill();
            canvas.beginText();
            canvas.setColorFill(Color.WHITE);
            canvas.setFontAndSize(font, 8);
            canvas.showTextAligned(PdfContentByte.ALIGN_CENTER, text, x + boxWidth / 2, y + 6, 0);
            canvas.endText();
        }
        Image plot = Image.getInstance(canvas);
        plot.setAlignment(Image.MIDDLE);
        document.add(plot);
        centered("FONDO DEL ESCENARIO", SMALL);
    }

    private static Font font(Style style) {
        return switch (style) {
            case NORMAL -> NORMAL;
            case SMALL -> SMALL;
            case STRONG -> LABEL;
        };
    }

    private static float within(float value, float max) {
        return Math.max(2, Math.min(value, max));
    }

    private void centered(String text, Font font) {
        Paragraph paragraph = new Paragraph(text, font);
        paragraph.setAlignment(Element.ALIGN_CENTER);
        document.add(paragraph);
    }
}
