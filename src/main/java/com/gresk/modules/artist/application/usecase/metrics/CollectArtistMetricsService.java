package com.gresk.modules.artist.application.usecase.metrics;

import com.gresk.modules.artist.application.port.in.metrics.CollectArtistMetricsUseCase;
import com.gresk.modules.artist.domain.model.metrics.ArtistMetricsSnapshot;
import com.gresk.modules.artist.domain.model.profile.Artist;
import com.gresk.modules.artist.domain.port.out.metrics.ArtistMetricsPort;
import com.gresk.modules.artist.domain.port.out.metrics.ArtistMetricsSnapshotRepository;
import com.gresk.modules.artist.domain.port.out.profile.ArtistRepository;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;

/** Llama a Spotify fuera de cualquier transacción y guarda cada artista por separado: si uno falla, los demás siguen. */
@Slf4j
@Service
@RequiredArgsConstructor
public class CollectArtistMetricsService implements CollectArtistMetricsUseCase {

    private final ArtistRepository artists;
    private final ArtistMetricsPort spotify;
    private final ArtistMetricsSnapshotRepository snapshots;

    @Override
    public void execute() {
        LocalDate today = SnapshotDates.today();
        int saved = 0;
        for (ArtistId id : artists.findIdsOnSpotify()) {
            try {
                if (collect(id, today)) saved++;
            } catch (RuntimeException e) {   // Spotify caído o un perfil borrado no paran el resto
                log.warn("Could not collect Spotify metrics for artist {}", id.value(), e);
            }
        }
        log.info("Spotify metrics collected for {} artist(s)", saved);
    }

    private boolean collect(ArtistId id, LocalDate today) {
        if (snapshots.existsFor(id, today)) return false;
        Optional<Artist> artist = artists.findById(id);   // puede haberse borrado desde que empezó el job
        if (artist.isEmpty()) return false;
        snapshots.save(ArtistMetricsSnapshot.of(id, today, spotify.fetchMetrics(artist.get().getSpotifyProfile().artistId())));
        return true;
    }
}
