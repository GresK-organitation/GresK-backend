package com.gresk.modules.trends.domain.model;

import com.gresk.modules.trends.domain.exception.InvalidChronicleTransitionException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ChronicleTest {

    private static final Instant NOW = Instant.parse("2026-12-24T10:00:00Z");
    private static final Instant YESTERDAY = NOW.minusSeconds(86_400);
    private static final String LINK = "https://medio.example/a";

    private final FeedSource source = FeedSource.register("Medio", "https://medio.example/feed", "https://medio.example", NOW);

    @Test
    void publicar_saleVisibleYAtribuidaASuMedio() {
        Chronicle chronicle = Chronicle.publish(new FeedEntry("g1", " Título ", "Resumen", LINK, YESTERDAY), source, NOW);

        assertThat(chronicle.getStatus()).isEqualTo(ChronicleStatus.PUBLISHED);
        assertThat(chronicle.getTitle()).isEqualTo("Título");
        assertThat(chronicle.getExcerpt().value()).isEqualTo("Resumen");
        assertThat(chronicle.getSource()).isEqualTo(new SourceAttribution("Medio", "https://medio.example"));
        assertThat(chronicle.getFeedSourceId()).isEqualTo(source.getId());
        assertThat(chronicle.getOriginalPublishedAt()).isEqualTo(YESTERDAY);
        assertThat(chronicle.getIngestedAt()).isEqualTo(NOW);
    }

    @Test
    void publicar_sinResumen_usaElTituloComoExtracto() {
        assertThat(Chronicle.publish(new FeedEntry("g1", "Título", " ", LINK, YESTERDAY), source, NOW).getExcerpt().value()).isEqualTo("Título");
    }

    @Test
    void publicar_sinFechaOConUnaFutura_usaLaDeAhora() {
        assertThat(Chronicle.publish(new FeedEntry("g1", "Título", "", LINK, null), source, NOW).getOriginalPublishedAt()).isEqualTo(NOW);
        assertThat(Chronicle.publish(new FeedEntry("g1", "Título", "", LINK, NOW.plusSeconds(60)), source, NOW).getOriginalPublishedAt()).isEqualTo(NOW);
    }

    @Test
    void publicar_recortaLoQueNoCabe() {
        Chronicle chronicle = Chronicle.publish(new FeedEntry("g1", "t".repeat(600), "r".repeat(600), LINK, NOW), source, NOW);

        assertThat(chronicle.getTitle()).hasSize(500).endsWith("…");
        assertThat(chronicle.getExcerpt().value()).hasSize(ChronicleExcerpt.MAX_LENGTH).endsWith("…");
    }

    @Test
    void recortar_noParteUnEmojiPorLaMitad() {
        String excerpt = ChronicleExcerpt.truncate("a".repeat(218) + "🎸 y más texto").value();

        assertThat(excerpt).isEqualTo("a".repeat(218) + "…");
    }

    @Test
    void extracto_vacioODemasiadoLargo_noSePuedeCrear() {
        assertThatIllegalArgumentException().isThrownBy(() -> new ChronicleExcerpt(" "));
        assertThatIllegalArgumentException().isThrownBy(() -> new ChronicleExcerpt("a".repeat(221)));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "javascript:alert(1)", "/ruta/suelta", "ftp://medio.example/a", "https://", "https://usuario@medio.example/a", "https://medio .example"})
    void publicar_sinUnEnlaceWeb_noSePuede(String link) {
        FeedEntry entry = new FeedEntry("g1", "Título", "", link, NOW);

        assertThat(entry.isPublishable()).isFalse();
        assertThatIllegalArgumentException().isThrownBy(() -> Chronicle.publish(entry, source, NOW));
    }

    @Test
    void entrada_sinTitulo_noSePuedePublicar() {
        assertThat(new FeedEntry("g1", null, "Resumen", LINK, NOW).isPublishable()).isFalse();
        assertThat(new FeedEntry("g1", "Título", null, "https://medio.example/" + "a".repeat(2048), NOW).isPublishable()).isFalse();
    }

    @Test
    void entrada_sinIdentificador_seIdentificaPorSuEnlaceYUnoLarguisimoPorSuHuella() {
        assertThat(new FeedEntry(" ", "Título", "", LINK, NOW).guid()).isEqualTo(LINK);
        String huge = "x".repeat(501);
        assertThat(new FeedEntry(huge, "Título", "", LINK, NOW).guid()).hasSize(64).isEqualTo(new FeedEntry(huge, "Otro", "", LINK, NOW).guid());
    }

    @Test
    void ocultar_soloUnaVez() {
        Chronicle chronicle = Chronicle.publish(new FeedEntry("g1", "Título", "", LINK, NOW), source, NOW);
        chronicle.hide();

        assertThat(chronicle.getStatus()).isEqualTo(ChronicleStatus.HIDDEN);
        assertThatThrownBy(chronicle::hide).isInstanceOf(InvalidChronicleTransitionException.class);
    }
}
