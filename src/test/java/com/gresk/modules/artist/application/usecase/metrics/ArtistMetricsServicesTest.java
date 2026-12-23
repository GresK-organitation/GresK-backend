package com.gresk.modules.artist.application.usecase.metrics;

import com.gresk.modules.artist.application.usecase.Artists;
import com.gresk.modules.artist.application.usecase.InMemoryArtists;
import com.gresk.modules.artist.application.usecase.profile.OwnedArtists;
import com.gresk.modules.artist.domain.exception.metrics.ArtistMetricsNotFoundException;
import com.gresk.modules.artist.domain.exception.metrics.ArtistTractionNotFoundException;
import com.gresk.modules.artist.domain.exception.profile.ArtistNotFoundException;
import com.gresk.modules.artist.domain.model.metrics.ArtistMetricsReading;
import com.gresk.modules.artist.domain.model.metrics.ArtistMetricsSnapshot;
import com.gresk.modules.artist.domain.model.metrics.ArtistTractionReading;
import com.gresk.modules.artist.domain.port.out.metrics.ArtistMetricsPort;
import com.gresk.modules.artist.domain.port.out.metrics.ArtistMetricsSnapshotRepository;
import com.gresk.modules.artist.domain.port.out.metrics.ArtistTractionPort;
import com.gresk.modules.artist.domain.port.out.metrics.ArtistTractionSnapshotRepository;
import com.gresk.modules.artist.domain.port.out.metrics.TourHistoryPort;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ArtistMetricsServicesTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID OTHER = UUID.randomUUID();
    private static final LocalDate TODAY = LocalDate.now(ZoneId.of("Europe/Madrid"));

    private final InMemoryArtists artists = new InMemoryArtists();
    private final OwnedArtists owned = new OwnedArtists(artists);
    private final ArtistMetricsSnapshotRepository metrics = mock();
    private final ArtistTractionSnapshotRepository traction = mock();

    @Test
    void spotify_mideSoloLosVinculadosYNoRepiteElMismoDia() {
        artists.save(Artists.of(PROMOTER, "Sin vincular"));
        ArtistId fails = artists.save(Artists.onSpotify(PROMOTER, "Falla", "sp-falla")).getId();
        ArtistId measured = artists.save(Artists.onSpotify(PROMOTER, "Medida hoy", "sp-hoy")).getId();
        ArtistId pending = artists.save(Artists.onSpotify(PROMOTER, "Pendiente", "sp-ok")).getId();
        ArtistMetricsPort spotify = mock();
        when(spotify.fetchMetrics("sp-falla")).thenThrow(new IllegalStateException("Spotify caído"));
        when(spotify.fetchMetrics("sp-ok")).thenReturn(new ArtistMetricsReading(41, 900, TODAY, 7));
        when(metrics.existsFor(measured, TODAY)).thenReturn(true);

        new CollectArtistMetricsService(artists, spotify, metrics).execute();

        verify(spotify, never()).fetchMetrics("sp-hoy");
        verify(metrics, never()).save(argThat(snapshot -> snapshot.artistId().equals(fails)));
        verify(metrics).save(argThat(snapshot -> snapshot.artistId().equals(pending) && snapshot.snapshotDate().equals(TODAY)
                && snapshot.spotifyPopularity() == 41 && snapshot.totalReleases() == 7));
    }

    @Test
    void bandsintown_mideLosQueConoceYNoRepiteElMismoDia() {
        ArtistId known = artists.save(Artists.of(PROMOTER, "Conocida")).getId();
        ArtistId measured = artists.save(Artists.of(PROMOTER, "Medida hoy")).getId();
        artists.save(Artists.of(PROMOTER, "Desconocida"));
        artists.save(Artists.of(PROMOTER, "Falla"));
        ArtistTractionPort bandsintown = mock();
        when(bandsintown.fetchTraction("Desconocida")).thenReturn(Optional.empty());
        when(bandsintown.fetchTraction("Falla")).thenThrow(new IllegalStateException());
        when(bandsintown.fetchTraction("Conocida")).thenReturn(Optional.of(new ArtistTractionReading(1500, null)));
        when(traction.existsFor(measured, TODAY)).thenReturn(true);

        new CollectArtistTractionService(artists, bandsintown, traction).execute();

        verify(bandsintown, never()).fetchTraction("Medida hoy");
        verify(traction).save(any());
        verify(traction).save(argThat(snapshot -> snapshot.artistId().equals(known) && snapshot.bandsintownFollowers() == 1500
                && snapshot.cityAudience().isEmpty()));
    }

    @Test
    void purga_conservaUnAno() {
        new PurgeArtistSnapshotsService(metrics, traction).execute();

        verify(metrics).deleteOlderThan(TODAY.minusDays(365));
        verify(traction).deleteOlderThan(TODAY.minusDays(365));
    }

    @Test
    void consultas_soloDeUnArtistaPropioYConMediciones() {
        ArtistId id = artists.save(Artists.of(PROMOTER, "Mourn")).getId();
        TourHistoryPort history = mock();
        GetArtistSpotifyMetricsService getMetrics = new GetArtistSpotifyMetricsService(owned, metrics);
        GetArtistTractionService getTraction = new GetArtistTractionService(owned, traction);
        GetArtistTourHistoryService getHistory = new GetArtistTourHistoryService(owned, history);

        assertThatThrownBy(() -> getMetrics.execute(id.value(), PROMOTER)).isInstanceOf(ArtistMetricsNotFoundException.class);
        assertThatThrownBy(() -> getTraction.execute(id.value(), PROMOTER)).isInstanceOf(ArtistTractionNotFoundException.class);
        assertThat(getHistory.execute(id.value(), PROMOTER)).isEmpty();
        verify(history).findPastPerformances(id, PromoterId.of(PROMOTER));

        assertThatThrownBy(() -> getMetrics.execute(id.value(), OTHER)).isInstanceOf(ArtistNotFoundException.class);
        assertThatThrownBy(() -> getTraction.execute(id.value(), OTHER)).isInstanceOf(ArtistNotFoundException.class);
        assertThatThrownBy(() -> getHistory.execute(id.value(), OTHER)).isInstanceOf(ArtistNotFoundException.class);

        ArtistMetricsSnapshot last = ArtistMetricsSnapshot.of(id, TODAY, new ArtistMetricsReading(1, 2, null, 3));
        when(metrics.findLatestByArtistId(id)).thenReturn(Optional.of(last));
        assertThat(getMetrics.execute(id.value(), PROMOTER)).isEqualTo(last);
    }
}
