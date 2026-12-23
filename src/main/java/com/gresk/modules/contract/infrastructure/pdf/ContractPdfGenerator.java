package com.gresk.modules.contract.infrastructure.pdf;

import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.port.out.ContractPdfPort;
import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.modules.contract.domain.model.valueobject.*;
import com.gresk.modules.contract.domain.service.ContractTokens;
import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.*;
import com.lowagie.text.pdf.draw.LineSeparator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.util.List;

/** El único PDF de un contrato: sale de lo que el contrato tiene, con su aspecto. */
@Slf4j
@Component
@RequiredArgsConstructor
public class ContractPdfGenerator implements ContractPdfPort {

    private static final float MIN_CLAUSE_HEIGHT = 70;
    private static final Font LABEL  = new Font(Font.HELVETICA, 10, Font.BOLD, Color.BLACK);
    private static final Font NORMAL = new Font(Font.HELVETICA, 10, Font.NORMAL, Color.BLACK);
    private static final Font SMALL  = new Font(Font.HELVETICA, 8, Font.NORMAL, Color.DARK_GRAY);

    private final ContractAssets assets;

    @Override
    public byte[] generate(Contract contract) {
        ContractAssets.Assets extra = assets.forContract(contract);
        ContractLayout layout = contract.getLayout() != null
                ? contract.getLayout() : ContractLayout.branded(CompanyBranding.none());
        Color accent = Color.decode(layout.accentColor());
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 50, 50, 50, 70);
            PdfWriter writer = PdfWriter.getInstance(doc, out);
            writer.setPageEvent(new Footer(layout));
            doc.open();

            addLogo(doc, extra.logo(), layout);
            addTitle(doc, contract, layout, accent);
            if (layout.intro() != null) {
                Paragraph intro = new Paragraph(resolve(layout.intro(), contract, extra), NORMAL);
                intro.setSpacingBefore(10);
                doc.add(intro);
            }

            section(doc, "PARTES CONTRATANTES", accent);
            addParties(doc, contract);

            if (contract.getPerformanceDetails() != null) {
                section(doc, "DETALLES DE LA ACTUACIÓN", accent);
                addPerformance(doc, contract.getPerformanceDetails());
            }
            if (contract.getFinancialTerms() != null) {
                section(doc, "CONDICIONES ECONÓMICAS", accent);
                addFinancialTerms(doc, contract.getFinancialTerms());
            }
            if (!contract.getClauses().isEmpty()) {
                section(doc, "CLÁUSULAS", accent);
                int number = 1;
                for (ContractClause clause : contract.getClauses()) {
                    // Un título no se queda solo al pie: si no caben él y unas líneas, se pasa de página.
                    if (writer.getVerticalPosition(true) - doc.bottom() < MIN_CLAUSE_HEIGHT) doc.newPage();
                    Paragraph title = new Paragraph(number++ + ". " + resolve(clause.title(), contract, extra), LABEL);
                    title.setSpacingBefore(8);
                    doc.add(title);
                    doc.add(new Paragraph(resolve(clause.content(), contract, extra), NORMAL));
                }
            }
            addSignatures(doc, contract);

            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            log.error("Error generating contract PDF for {}: {}", contract.getReferenceNumber(), e.getMessage(), e);
            throw new RuntimeException("Failed to generate contract PDF", e);
        }
    }

    private static String resolve(String text, Contract contract, ContractAssets.Assets extra) {
        String resolved = ContractTokens.resolve(text, contract, extra.artistName());
        return resolved == null ? "" : resolved;
    }

    private void addLogo(Document doc, Logo logo, ContractLayout layout) throws Exception {
        if (logo == null) return;
        Image image = Image.getInstance(logo.content());
        float height = switch (layout.logoSize()) {
            case "SMALL" -> 32;
            case "LARGE" -> 80;
            default -> 52;
        };
        image.scaleToFit(height * 4, height);
        image.setAlignment(switch (layout.logoPosition()) {
            case "CENTER" -> Image.MIDDLE;
            case "RIGHT" -> Image.RIGHT;
            default -> Image.LEFT;
        });
        doc.add(image);
    }

    private void addTitle(Document doc, Contract contract, ContractLayout layout, Color accent) throws DocumentException {
        String text = layout.title() != null ? layout.title() : "CONTRATO DE " + typeLabel(contract.getType());
        Paragraph title = new Paragraph(text, new Font(Font.HELVETICA, 18, Font.BOLD, accent));
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingBefore(10);
        doc.add(title);
        Paragraph ref = new Paragraph("Ref: " + contract.getReferenceNumber(), SMALL);
        ref.setAlignment(Element.ALIGN_CENTER);
        doc.add(ref);
    }

    private void section(Document doc, String title, Color accent) throws DocumentException {
        Paragraph heading = new Paragraph(title, new Font(Font.HELVETICA, 11, Font.BOLD, accent));
        heading.setSpacingBefore(14);
        doc.add(heading);
        LineSeparator line = new LineSeparator();
        line.setLineColor(accent);
        doc.add(line);
    }

    private void addParties(Document doc, Contract contract) throws DocumentException {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setSpacingBefore(8);
        table.addCell(partyCell("PARTE A", contract.getPartyA()));
        table.addCell(partyCell("PARTE B", contract.getPartyB()));
        doc.add(table);
    }

    private PdfPCell partyCell(String heading, ContractParty party) {
        StringBuilder text = new StringBuilder();
        if (party != null) {
            line(text, party.name());
            if (party.taxId() != null) line(text, "NIF/CIF: " + party.taxId());
            line(text, party.address());
            if (party.signatoryName() != null) {
                line(text, "Firma: " + party.signatoryName()
                        + (party.signatoryRole() != null ? ", " + party.signatoryRole() : ""));
            }
            line(text, party.email());
        }
        PdfPCell cell = new PdfPCell();
        cell.setPadding(6);
        cell.addElement(new Paragraph(heading, LABEL));
        cell.addElement(new Paragraph(text.isEmpty() ? "________" : text.toString().trim(), NORMAL));
        return cell;
    }

    private static void line(StringBuilder text, String value) {
        if (value != null) text.append(value).append('\n');
    }

    private void addPerformance(Document doc, PerformanceDetails p) throws DocumentException {
        if (p.venue() != null) doc.add(new Paragraph("Recinto: " + p.venue(), NORMAL));
        if (p.eventDate() != null) doc.add(new Paragraph("Fecha: " + ContractTokens.longDate(p.eventDate()), NORMAL));
        if (p.showTime() != null) doc.add(new Paragraph("Horario: " + p.showTime(), NORMAL));
        if (p.durationMinutes() != null) doc.add(new Paragraph("Duración aproximada: " + p.durationMinutes() + " minutos", NORMAL));
    }

    private void addFinancialTerms(Document doc, FinancialTerms terms) throws DocumentException {
        if (terms.feeAmount() != null) {
            doc.add(new Paragraph("Caché: " + ContractTokens.money(terms.feeAmount(), terms.feeCurrency()), LABEL));
        }
        List<PaymentTerm> payments = terms.paymentTerms();
        if (payments != null && !payments.isEmpty()) {
            PdfPTable table = new PdfPTable(3);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{4f, 1f, 2f});
            table.setSpacingBefore(6);
            for (String header : List.of("Concepto", "%", "Método")) table.addCell(cell(header, LABEL));
            for (PaymentTerm payment : payments) {
                table.addCell(cell(payment.description(), NORMAL));
                table.addCell(cell(payment.percentage().stripTrailingZeros().toPlainString() + " %", NORMAL));
                table.addCell(cell(payment.method(), NORMAL));
            }
            doc.add(table);
        }
        WithholdingTax wht = terms.withholdingTax();
        if (wht != null && wht.type() != WithholdingTaxType.NONE) {
            String rate = wht.ratePercentage() == null ? "" : " " + wht.ratePercentage().stripTrailingZeros().toPlainString() + " %";
            String amount = wht.withheldAmount() == null ? "" : ": " + ContractTokens.money(wht.withheldAmount(), terms.feeCurrency());
            String name = switch (wht.type()) {
                case IRPF_DOMESTIC -> "Retención IRPF";
                case IRNR_NON_RESIDENT -> "Retención IRNR";
                case EU_REVERSE_CHARGE -> "Inversión del sujeto pasivo (UE)";
                case NONE -> "";
            };
            doc.add(new Paragraph(name + rate + amount, NORMAL));
        }
    }

    private void addSignatures(Document doc, Contract contract) throws DocumentException {
        String city = contract.getContractCity() != null ? contract.getContractCity() : "________";
        String date = contract.getContractDate() != null ? ContractTokens.longDate(contract.getContractDate()) : "________";
        // La línea de lugar y fecha va dentro de la tabla: así nunca se separa de las casillas de firma.
        PdfPCell place = new PdfPCell(new Phrase("En " + city + ", a " + date
                + (contract.getJurisdiction() != null ? " · Jurisdicción: " + contract.getJurisdiction() : ""), NORMAL));
        place.setColspan(2);
        place.setBorder(Rectangle.NO_BORDER);
        place.setPaddingBottom(10);

        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setSpacingBefore(20);
        table.setKeepTogether(true);
        table.addCell(place);
        for (String side : List.of("Firma · Parte A", "Firma · Parte B")) {
            PdfPCell cell = new PdfPCell(new Phrase(side, SMALL));
            cell.setFixedHeight(70);
            cell.setPadding(6);
            cell.setBorder(Rectangle.BOX);
            table.addCell(cell);
        }
        doc.add(table);
    }

    private PdfPCell cell(String text, Font font) {
        PdfPCell c = new PdfPCell(new Phrase(text != null ? text : "", font));
        c.setPadding(4);
        c.setBorderWidth(0.5f);
        return c;
    }

    private String typeLabel(ContractType type) {
        return switch (type) {
            case PERFORMANCE      -> "ACTUACIÓN EN DIRECTO";
            case REPRESENTATION   -> "REPRESENTACIÓN ARTÍSTICA";
            case TICKETING        -> "VENTA DE ENTRADAS";
            case PRIVATE_FESTIVAL -> "FESTIVAL PRIVADO";
        };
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
            float center = (document.left() + document.right()) / 2;
            if (layout.footer() != null) {
                ColumnText column = new ColumnText(canvas);
                column.setSimpleColumn(new Phrase(layout.footer(), SMALL), document.left(), 24,
                        document.right(), 58, 10, Element.ALIGN_CENTER);
                try {
                    column.go();
                } catch (DocumentException e) {
                    throw new IllegalStateException(e);
                }
            }
            if (layout.pageNumbers()) {
                ColumnText.showTextAligned(canvas, Element.ALIGN_RIGHT,
                        new Phrase("Página " + writer.getPageNumber(), SMALL), document.right(), 18, 0);
            }
        }
    }
}
