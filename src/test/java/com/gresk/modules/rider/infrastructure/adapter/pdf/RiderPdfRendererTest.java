package com.gresk.modules.rider.infrastructure.adapter.pdf;

import com.gresk.modules.rider.api.RiderItemCategory;
import com.gresk.modules.rider.domain.model.Rider;
import com.gresk.modules.rider.domain.model.Riders;
import com.gresk.modules.rider.domain.model.valueobject.EquipmentEquivalence;
import com.gresk.modules.rider.domain.model.valueobject.LineItemRequest;
import com.gresk.modules.rider.domain.model.valueobject.RiderSheet;
import com.gresk.modules.rider.domain.model.valueobject.SoundCheck;
import com.gresk.modules.rider.domain.model.valueobject.StageDimensions;
import com.gresk.modules.rider.domain.model.valueobject.StageElement;
import com.gresk.modules.rider.domain.model.valueobject.StageElementType;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RiderPdfRendererTest {

    private final RiderPdfRenderer renderer = new RiderPdfRenderer();
    private final UUID artist = UUID.randomUUID();
    private final UUID promoter = UUID.randomUUID();

    private static String text(byte[] pdf) throws IOException {
        PdfReader reader = new PdfReader(pdf);
        StringBuilder text = new StringBuilder();
        for (int page = 1; page <= reader.getNumberOfPages(); page++) text.append(new PdfTextExtractor(reader).getTextFromPage(page)).append('\n');
        return text.toString();
    }

    @Test
    void separaLoTecnicoDeLaHospitalidad_ySoloCuentaLaAlternativaAprobada() throws IOException {
        Rider rider = Riders.draft(artist, promoter, Riders.item(RiderItemCategory.BACKLINE, "Ampli"), Riders.item(RiderItemCategory.OTHER, "Varios"),
                Riders.item(RiderItemCategory.CATERING, "Agua"));
        rider.proposeSubstitution(rider.getLineItems().get(0).id(), "Vox AC30", EquipmentEquivalence.ProposedBy.PROMOTER, null);
        rider.proposeSubstitution(rider.getLineItems().get(1).id(), "Descartado", EquipmentEquivalence.ProposedBy.PROMOTER, null);
        rider.decideSubstitution(rider.getLineItems().get(0).id(), true);

        String text = text(renderer.render(rider, "Rosalía", null));
        assertThat(text).contains("Rosalía", "Gira", "Marca: Fender", "Sustitución aprobada: Vox AC30", "Ancho: 8 m", "45 minutos", "Ana",
                "Técnica", "Sin gluten", "FONDO DEL ESCENARIO").doesNotContain("Descartado");
        assertThat(text.indexOf("Varios")).isLessThan(text.indexOf("Hospitalidad"));
        assertThat(text.indexOf("Hospitalidad")).isLessThan(text.indexOf("Agua"));
    }

    @Test
    void unRiderVacio_diceLoQueFalta_yNoPintaHospitalidad() throws IOException {
        Rider empty = Rider.create(ArtistId.of(artist), PromoterId.of(promoter), RiderSheet.named("Vacío"), List.of());
        assertThat(text(renderer.render(empty, null, null))).contains("Rider", "Vacío", "Sin ítems", "Sin dimensiones especificadas", "No especificado")
                .doesNotContain("Hospitalidad", "FONDO");
    }

    @Test
    void todasLasCategoriasYElementosDelPlanoTienenNombre() throws IOException {
        LineItemRequest[] items = Arrays.stream(RiderItemCategory.values())
                .map(category -> new LineItemRequest(category, "x", 1, true, Map.of("model", "m", "channels", "8", "monitorMixes", "2", "otro", "z"), null))
                .toArray(LineItemRequest[]::new);
        Rider rider = Riders.draft(artist, promoter, items);
        rider.update(new RiderSheet("Todo", new SoundCheck(null, "Notas"), List.of(), new StageDimensions(null, null, BigDecimal.TEN, 4, true),
                Arrays.stream(StageElementType.values()).map(type -> new StageElement(null, type, 100.0, 0.0, 0, type == StageElementType.CUSTOM ? "Mío" : " "))
                        .toList(), null, null));
        assertThat(text(renderer.render(rider, "A", null))).contains("Iluminación", "Alojamiento", "Mezclas de monitor: 2", "Tarima de batería: Sí",
                "Altura mínima: 10 m", "Tomas de corriente: 4");
    }

    @Test
    void unLogoQueNoEsUnaImagen_seAvisaConElRider() {
        Rider rider = Riders.draft(artist, promoter);
        assertThatThrownBy(() -> renderer.render(rider, "A", new byte[]{1, 2, 3})).isInstanceOf(UncheckedIOException.class)
                .hasMessageContaining(rider.getId().toString());
    }
}
