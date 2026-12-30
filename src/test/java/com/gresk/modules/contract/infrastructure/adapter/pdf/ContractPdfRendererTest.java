package com.gresk.modules.contract.infrastructure.adapter.pdf;

import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.modules.contract.domain.model.Contracts;
import com.gresk.modules.contract.domain.model.valueobject.ContractClause;
import com.gresk.modules.contract.domain.model.valueobject.ContractLayout;
import com.gresk.modules.contract.domain.model.valueobject.ContractLinks;
import com.gresk.modules.contract.domain.model.valueobject.ContractTerms;
import com.gresk.modules.contract.domain.model.valueobject.FinancialTerms;
import com.gresk.modules.contract.domain.model.valueobject.Logo;
import com.gresk.modules.contract.domain.model.valueobject.LogoPosition;
import com.gresk.modules.contract.domain.model.valueobject.LogoSize;
import com.gresk.modules.contract.domain.model.valueobject.PaymentTerm;
import com.gresk.modules.contract.domain.model.valueobject.WithholdingTax;
import com.gresk.modules.contract.domain.model.valueobject.WithholdingTaxType;
import com.gresk.shared.domain.id.PromoterId;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ContractPdfRendererTest {

    private static final UUID PROMOTER = UUID.randomUUID();

    private final ContractPdfRenderer renderer = new ContractPdfRenderer();

    private static String text(byte[] pdf) throws IOException {
        PdfReader reader = new PdfReader(pdf);
        StringBuilder text = new StringBuilder();
        for (int page = 1; page <= reader.getNumberOfPages(); page++) text.append(new PdfTextExtractor(reader).getTextFromPage(page)).append('\n');
        return text.toString().replace('\u00a0', ' ').replaceAll(" +", " ");
    }

    private static byte[] png() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(120, 40, BufferedImage.TYPE_INT_RGB), "png", out);
        return out.toByteArray();
    }

    private static ContractTerms with(FinancialTerms financial, List<ContractClause> clauses) {
        return new ContractTerms(null, null, null, financial, clauses, null, null, null);
    }

    @Test
    void llevaTodoElContenido_conLosDatosSustituidos() throws IOException {
        String text = text(renderer.render(Contracts.draft(PROMOTER), "Rosalía", null));
        assertThat(text).contains("CONTRATO DE ACTUACIÓN EN DIRECTO", "Ref: GRK-2026-001", "Mi Promotora SL", "NIF/CIF: B1", "Firma: Ana, Gerente", "Agencia Sur",
                "Recinto: Sala Apolo", "Fecha: 1 de mayo de 2027", "Horario: 21:30", "90 minutos", "Caché: 1.500,50 €", "Anticipo", "40 %",
                "Retención IRNR 19 %: 285,10 €", "1. Objeto", "Rosalía actúa en Sala Apolo.", "2. Pago", "En Girona, a 10 de enero de 2027", "Jurisdicción: Barcelona");
        assertThat(text).doesNotContain("[");
    }

    @Test
    void unContratoVacio_dejaHuecosYNoPintaApartadosVacios() throws IOException {
        Contract empty = Contracts.draft(PROMOTER, Contracts.empty(), ContractLinks.none());
        empty.design(null);
        assertThat(text(renderer.render(empty, null, null))).contains("PARTES CONTRATANTES", "En ________, a ________")
                .doesNotContain("DETALLES", "CONDICIONES", "CLÁUSULAS");
    }

    @Test
    void elAspecto_cambiaTituloTextosYLogo() throws IOException {
        Logo logo = Logo.create(PromoterId.of(PROMOTER), png(), "image/png");
        for (LogoPosition position : List.of(LogoPosition.LEFT, LogoPosition.CENTER, LogoPosition.RIGHT)) {
            Contract contract = Contracts.draft(PROMOTER);
            contract.design(new ContractLayout("Mi título", "Con [Contraparte].", "Pie propio", logo.id(), position, LogoSize.LARGE, "#FF3B00", true));
            byte[] pdf = renderer.render(contract, null, logo);
            assertThat(text(pdf)).contains("Mi título", "Con Agencia Sur.", "Pie propio").doesNotContain("ACTUACIÓN EN DIRECTO");
            assertThat(pdf.length).isGreaterThan(renderer.render(contract, null, null).length);
        }
    }

    @Test
    void unContratoLargo_ocupaVariasPaginasNumeradas() throws IOException {
        List<ContractClause> clauses = IntStream.rangeClosed(1, 40).mapToObj(i -> new ContractClause(i, "Cláusula", "Texto largo. ".repeat(40))).toList();
        Contract contract = Contracts.draft(PROMOTER, with(null, clauses), ContractLinks.none());
        byte[] pdf = renderer.render(contract, null, null);
        assertThat(new PdfReader(pdf).getNumberOfPages()).isGreaterThan(2);
        assertThat(text(pdf)).contains("40. Cláusula");
    }

    @Test
    void losDatosAMedias_noRompenElPdf() throws IOException {
        for (WithholdingTaxType type : WithholdingTaxType.values()) {
            FinancialTerms financial = new FinancialTerms(null, "USD", List.of(new PaymentTerm(null, null, null, false)), new WithholdingTax(type, null, null, null, null));
            String text = text(renderer.render(Contracts.draft(PROMOTER, with(financial, List.of(new ContractClause(1, null, null))), ContractLinks.none()), null, null));
            assertThat(text).contains("CONDICIONES ECONÓMICAS").doesNotContain("null", "Caché");
        }
        for (ContractType type : ContractType.values()) {
            Contract contract = Contract.create(PromoterId.of(PROMOTER), type, "GRK-1", Contracts.empty(), Contracts.layout(), ContractLinks.none());
            assertThat(text(renderer.render(contract, null, null))).contains("CONTRATO DE");
        }
    }

    @Test
    void unLogoDanado_seAvisaConElContrato() {
        Contract contract = Contracts.draft(PROMOTER);
        Logo broken = Logo.create(PromoterId.of(PROMOTER), new byte[]{1, 2, 3}, "image/png");
        assertThatThrownBy(() -> renderer.render(contract, null, broken)).isInstanceOf(UncheckedIOException.class)
                .hasMessageContaining(contract.getId().toString());
    }
}
