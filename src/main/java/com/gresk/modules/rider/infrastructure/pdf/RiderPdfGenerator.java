package com.gresk.modules.rider.infrastructure.pdf;

import com.lowagie.text.Image;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfTemplate;
import com.gresk.modules.rider.domain.model.RiderItemCategory;
import com.gresk.modules.rider.domain.model.StageElementType;
import com.gresk.modules.rider.domain.model.valueobject.SubstitutionStatus;
import com.gresk.modules.rider.domain.model.RiderLineItem;
import com.gresk.modules.rider.domain.model.TechnicalRider;
import com.gresk.modules.rider.domain.model.valueobject.StageDimensions;
import com.gresk.modules.rider.domain.model.valueobject.StageElement;
import com.gresk.modules.rider.domain.model.valueobject.StaffMember;
import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class RiderPdfGenerator {

    private static final Font TITLE_FONT   = new Font(Font.HELVETICA, 20, Font.BOLD, Color.BLACK);
    private static final Font HEADING_FONT = new Font(Font.HELVETICA, 13, Font.BOLD, new Color(30, 80, 160));
    private static final Font LABEL_FONT   = new Font(Font.HELVETICA, 10, Font.BOLD, Color.BLACK);
    private static final Font NORMAL_FONT  = new Font(Font.HELVETICA, 10, Font.NORMAL, Color.BLACK);
    private static final Font SMALL_FONT   = new Font(Font.HELVETICA, 8, Font.NORMAL, Color.DARK_GRAY);
    private static final Color TABLE_HEADER_BG = new Color(220, 230, 245);

    public byte[] generate(TechnicalRider rider, String artistName) {
        return generate(rider, artistName, null);
    }

    /** @param logo logo de la promotora (PNG o JPG), o null */
    public byte[] generate(TechnicalRider rider, String artistName, byte[] logo) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 40, 40, 50, 50);
            PdfWriter writer = PdfWriter.getInstance(doc, out);
            doc.open();

            if (logo != null) {
                Image image = Image.getInstance(logo);
                image.scaleToFit(160, 40);
                image.setAlignment(Image.MIDDLE);
                doc.add(image);
            }
            addHeader(doc, rider, artistName);
            List<RiderLineItem> technical = rider.getLineItems().stream().filter(i -> !isHospitality(i)).toList();
            List<RiderLineItem> hospitality = rider.getLineItems().stream().filter(this::isHospitality).toList();

            addSection(doc, "Técnico");
            addLineItemsTable(doc, technical);
            addSubsection(doc, "Escenario");
            addStageDimensions(doc, rider.getStageDimensions());
            addStagePlot(writer, doc, rider.getStageElements());
            addSubsection(doc, "Prueba de sonido");
            addSoundCheck(doc, rider);
            if (!rider.getStaff().isEmpty()) {
                addSubsection(doc, "Equipo que viaja");
                addStaffTable(doc, rider.getStaff());
            }
            addNotes(doc, "Notas técnicas", rider.getAdditionalNotes());

            if (!hospitality.isEmpty() || rider.getHospitalityNotes() != null) {
                addSection(doc, "Hospitalidad");
                if (!hospitality.isEmpty()) addLineItemsTable(doc, hospitality);
                addNotes(doc, "Notas de hospitalidad", rider.getHospitalityNotes());
            }

            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            log.error("Error generating rider PDF for rider {}: {}", rider.getId(), e.getMessage(), e);
            throw new RuntimeException("Failed to generate rider PDF", e);
        }
    }

    // ── Sections ─────────────────────────────────────────────────────────────

    private void addHeader(Document doc, TechnicalRider rider, String artistName) throws DocumentException {
        Paragraph title = new Paragraph(artistName != null ? artistName : "Rider", TITLE_FONT);
        title.setAlignment(Element.ALIGN_CENTER);
        doc.add(title);

        Paragraph subtitle = new Paragraph(rider.getName(), HEADING_FONT);
        subtitle.setAlignment(Element.ALIGN_CENTER);
        doc.add(subtitle);

        String date = DateTimeFormatter.ofPattern("dd/MM/yyyy")
                .withZone(ZoneOffset.UTC)
                .format(rider.getUpdatedAt());
        Paragraph dateP = new Paragraph("Actualizado: " + date, SMALL_FONT);
        dateP.setAlignment(Element.ALIGN_CENTER);
        doc.add(dateP);
        doc.add(Chunk.NEWLINE);
        doc.add(new com.lowagie.text.pdf.draw.LineSeparator());
        doc.add(Chunk.NEWLINE);
    }

    private void addSection(Document doc, String title) throws DocumentException {
        doc.add(Chunk.NEWLINE);
        Paragraph h = new Paragraph(title, HEADING_FONT);
        doc.add(h);
        doc.add(new com.lowagie.text.pdf.draw.LineSeparator());
        doc.add(Chunk.NEWLINE);
    }

    private void addStaffTable(Document doc, List<StaffMember> staff) throws DocumentException {
        if (staff == null || staff.isEmpty()) {
            doc.add(new Paragraph("No especificado", SMALL_FONT));
            return;
        }
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(60);
        table.setWidths(new float[]{1f, 2f});
        addTableHeader(table, "Rol", "Nombre");
        for (StaffMember s : staff) {
            table.addCell(cell(s.role(), NORMAL_FONT));
            table.addCell(cell(s.name(), LABEL_FONT));
        }
        doc.add(table);
    }

    private void addSoundCheck(Document doc, TechnicalRider rider) throws DocumentException {
        if (rider.getSoundCheckDurationMinutes() != null) {
            doc.add(new Paragraph("Duración mínima: " + rider.getSoundCheckDurationMinutes() + " minutos", NORMAL_FONT));
        }
        if (rider.getSoundCheckNotes() != null && !rider.getSoundCheckNotes().isBlank()) {
            doc.add(new Paragraph(rider.getSoundCheckNotes(), NORMAL_FONT));
        }
        if (rider.getSoundCheckDurationMinutes() == null && (rider.getSoundCheckNotes() == null || rider.getSoundCheckNotes().isBlank())) {
            doc.add(new Paragraph("No especificado", SMALL_FONT));
        }
    }

    private void addStageDimensions(Document doc, StageDimensions sd) throws DocumentException {
        if (sd == null) { doc.add(new Paragraph("Sin dimensiones especificadas", SMALL_FONT)); return; }
        if (sd.widthMeters() != null)   doc.add(new Paragraph("Ancho: " + sd.widthMeters() + " m", NORMAL_FONT));
        if (sd.depthMeters() != null)   doc.add(new Paragraph("Fondo: " + sd.depthMeters() + " m", NORMAL_FONT));
        if (sd.minHeightMeters() != null) doc.add(new Paragraph("Altura mínima: " + sd.minHeightMeters() + " m", NORMAL_FONT));
        if (sd.powerOutlets() != null)  doc.add(new Paragraph("Tomas de corriente: " + sd.powerOutlets(), NORMAL_FONT));
        doc.add(new Paragraph("Tarima de batería: " + (sd.hasDrumRiser() ? "Sí" : "No"), NORMAL_FONT));
    }

    /** Plano visto desde arriba: el público arriba, como en el editor. */
    private void addStagePlot(PdfWriter writer, Document doc, List<StageElement> elements) throws DocumentException {
        if (elements == null || elements.isEmpty()) return;
        float width = doc.right() - doc.left();
        float height = width * 0.5f;
        Paragraph audience = new Paragraph("PÚBLICO", SMALL_FONT);
        audience.setAlignment(Element.ALIGN_CENTER);
        doc.add(audience);

        // Se dibuja en una plantilla que entra como imagen: así fluye con el texto y salta de página sola.
        PdfTemplate canvas = writer.getDirectContent().createTemplate(width, height);
        canvas.setLineWidth(1f);
        canvas.rectangle(0.5f, 0.5f, width - 1, height - 1);
        canvas.stroke();

        BaseFont font;
        try {
            font = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI, false);
        } catch (java.io.IOException e) {
            throw new DocumentException(e);
        }
        for (StageElement el : elements) {
            String label = el.label() != null && !el.label().isBlank() ? el.label() : elementName(el.type());
            float boxWidth = Math.max(46, font.getWidthPoint(label, 8) + 10);
            float x = (float) (el.xPercent() / 100) * width - boxWidth / 2;
            float y = height - (float) (el.yPercent() / 100) * height - 9;
            x = Math.max(2, Math.min(x, width - boxWidth - 2));
            y = Math.max(2, Math.min(y, height - 20));
            canvas.setColorFill(Color.BLACK);
            canvas.rectangle(x, y, boxWidth, 18);
            canvas.fill();
            canvas.beginText();
            canvas.setColorFill(Color.WHITE);
            canvas.setFontAndSize(font, 8);
            canvas.showTextAligned(PdfContentByte.ALIGN_CENTER, label, x + boxWidth / 2, y + 6, 0);
            canvas.endText();
        }
        Image plot = Image.getInstance(canvas);
        plot.setAlignment(Image.MIDDLE);
        doc.add(plot);
        Paragraph back = new Paragraph("FONDO DEL ESCENARIO", SMALL_FONT);
        back.setAlignment(Element.ALIGN_CENTER);
        doc.add(back);
    }

    private static String elementName(StageElementType type) {
        return switch (type) {
            case DRUM_KIT -> "Batería";
            case GUITAR_AMP -> "Amp guitarra";
            case BASS_AMP -> "Amp bajo";
            case VOCAL_MIC -> "Micrófono";
            case KEYBOARD -> "Teclado";
            case PIANO -> "Piano";
            case MONITOR -> "Monitor";
            case DI_BOX -> "DI";
            case STAGE_BOX -> "Stage box";
            case CUSTOM -> "Otro";
        };
    }

    private boolean isHospitality(RiderLineItem item) {
        return switch (item.getCategory()) {
            case CATERING, DRESSING_ROOM, DIET, ACCOMMODATION, TRANSPORT -> true;
            default -> false;
        };
    }

    private static String categoryName(RiderItemCategory category) {
        return switch (category) {
            case SOUND_PA -> "Sonido / PA";
            case MICROPHONE -> "Micrófonos";
            case BACKLINE -> "Backline";
            case LIGHTING -> "Iluminación";
            case STAGE -> "Escenario";
            case CATERING -> "Catering";
            case DRESSING_ROOM -> "Camerino";
            case DIET -> "Dieta";
            case ACCOMMODATION -> "Alojamiento";
            case TRANSPORT -> "Transporte";
            case OTHER -> "Otros";
        };
    }

    private void addSubsection(Document doc, String title) throws DocumentException {
        Paragraph p = new Paragraph(title, LABEL_FONT);
        p.setSpacingBefore(10);
        p.setSpacingAfter(4);
        doc.add(p);
    }

    private void addNotes(Document doc, String title, String notes) throws DocumentException {
        if (notes == null || notes.isBlank()) return;
        addSubsection(doc, title);
        doc.add(new Paragraph(notes, NORMAL_FONT));
    }

    private void addLineItemsTable(Document doc, List<RiderLineItem> items) throws DocumentException {
        if (items.isEmpty()) {
            doc.add(new Paragraph("Sin ítems", SMALL_FONT));
            return;
        }
        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1.4f, 4f, 0.7f, 1.2f});
        addTableHeader(table, "Categoría", "Qué se necesita", "Cant.", "Prioridad");
        table.setHeaderRows(1);
        for (RiderLineItem item : items) {
            table.addCell(cell(categoryName(item.getCategory()), SMALL_FONT));
            String detail = formatAttributes(item.getAttributes());
            String text = item.getDescription()
                    + (detail.isEmpty() ? "" : "\n" + detail)
                    + (item.getNotes() != null ? "\n" + item.getNotes() : "")
                    + item.getEquivalence()
                          .filter(e -> e.status() == SubstitutionStatus.APPROVED)
                          .map(e -> "\nSustitución aprobada: " + e.proposedAlternative())
                          .orElse("");
            table.addCell(cell(text, NORMAL_FONT));
            table.addCell(cell(String.valueOf(item.getQuantity()), NORMAL_FONT));
            table.addCell(cell(item.isRequired() ? "Obligatorio" : "Opcional", SMALL_FONT));
        }
        doc.add(table);
    }

    private String formatAttributes(Map<String, String> attributes) {
        if (attributes == null || attributes.isEmpty()) return "";
        return attributes.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> attributeName(e.getKey()) + ": " + e.getValue())
                .reduce((a, b) -> a + " · " + b)
                .orElse("");
    }

    private static String attributeName(String key) {
        return switch (key) {
            case "brand" -> "Marca";
            case "model" -> "Modelo";
            case "channels" -> "Canales";
            case "monitorMixes" -> "Mezclas de monitor";
            default -> key;
        };
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void addTableHeader(PdfPTable table, String... headers) {
        for (String h : headers) {
            PdfPCell c = new PdfPCell(new Phrase(h, LABEL_FONT));
            c.setBackgroundColor(TABLE_HEADER_BG);
            c.setPadding(4);
            table.addCell(c);
        }
    }

    private PdfPCell cell(String text, Font font) {
        PdfPCell c = new PdfPCell(new Phrase(text != null ? text : "", font));
        c.setPadding(4);
        c.setBorderWidth(0.5f);
        return c;
    }

    private String nvl(String v) {
        return v != null ? v : "";
    }
}
