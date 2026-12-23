package com.gresk.modules.journal.domain.model;

import com.gresk.modules.journal.domain.exception.InvalidJournalEntryException;
import com.gresk.modules.journal.domain.exception.TooManyMediaItemsException;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.valueobject.AssetId;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JournalEntryTest {

    private static final ApproxDate DATE = new ApproxDate(LocalDate.of(2019, 1, 1), DatePrecision.YEAR);

    private final JournalEntry entry = JournalEntry.create(UserId.of(UUID.randomUUID()), JournalEntrySource.MANUAL,
            content("Radiohead", null, null, List.of()));

    @Test
    void elArtistaPuedeSerTextoLibreODelCatalogoPeroTieneQueHaberUno() {
        assertThat(entry.getContent().artistName()).isEqualTo("Radiohead");
        assertThat(content(null, ArtistId.generate(), null, List.of()).artistName()).isNull();
        assertThatThrownBy(() -> content(" ", null, null, List.of())).isInstanceOf(InvalidJournalEntryException.class);
    }

    @Test
    void lasNotasSeRecortanYTienenUnMaximo() {
        assertThat(content("Radiohead", null, "  Bien ", List.of()).notes()).isEqualTo("Bien");
        assertThat(content("Radiohead", null, "  ", List.of()).notes()).isNull();
        assertThatThrownBy(() -> content("Radiohead", null, "a".repeat(1001), List.of())).isInstanceOf(InvalidJournalEntryException.class);
    }

    @Test
    void admiteHastaDiezCriterios() {
        List<RatingCriterion> eleven = Collections.nCopies(11, new RatingCriterion("luces", 3));
        assertThat(content("Radiohead", null, null, eleven.subList(0, 10)).criteria()).hasSize(10);
        assertThatThrownBy(() -> content("Radiohead", null, null, eleven)).isInstanceOf(InvalidJournalEntryException.class);
    }

    @Test
    void corregirlaNoTocaLasFotos() {
        entry.addPhoto(AssetId.of("foto"));
        entry.update(content("Portishead", null, "Mejor", List.of()));

        assertThat(entry.getContent().artistName()).isEqualTo("Portishead");
        assertThat(entry.getMedia()).hasSize(1);
        assertThat(entry.getUpdatedAt()).isAfterOrEqualTo(entry.getCreatedAt());
    }

    @Test
    void admiteHastaDiezFotosYCincoVideos() {
        for (int i = 0; i < 10; i++) entry.addPhoto(AssetId.of("foto" + i));
        for (int i = 0; i < 5; i++) entry.addVideo(AssetId.of("clip" + i), 10);

        assertThat(entry.getMedia()).hasSize(15);
        assertThatThrownBy(() -> entry.addPhoto(AssetId.of("otra"))).isInstanceOf(TooManyMediaItemsException.class);
        assertThatThrownBy(() -> entry.addVideo(AssetId.of("otro"), 10)).isInstanceOf(TooManyMediaItemsException.class);
    }

    @Test
    void trasQuitarUnaFotoLaSiguienteVaAlFinal() {
        entry.addPhoto(AssetId.of("a"));
        entry.addPhoto(AssetId.of("b"));
        JournalMediaId first = entry.getMedia().getFirst().id();

        assertThat(entry.removeMedia(first)).isPresent();
        assertThat(entry.removeMedia(first)).as("quitarla otra vez no falla").isEmpty();
        entry.addPhoto(AssetId.of("c"));

        assertThat(entry.getMedia()).extracting(JournalMedia::displayOrder).containsExactly(1, 2);
    }

    private static JournalEntryContent content(String artistName, ArtistId artistId, String notes, List<RatingCriterion> criteria) {
        return new JournalEntryContent(artistName, artistId, DATE, null, null, null, notes, criteria, null, JournalVisibility.PRIVATE);
    }
}
