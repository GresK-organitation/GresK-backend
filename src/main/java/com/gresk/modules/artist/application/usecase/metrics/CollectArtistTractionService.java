package com.gresk.modules.artist.application.usecase.metrics;

import com.gresk.modules.artist.application.port.in.metrics.CollectArtistTractionUseCase;
import com.gresk.modules.artist.domain.model.metrics.ArtistTractionReading;
import com.gresk.modules.artist.domain.model.metrics.ArtistTractionSnapshot;
import com.gresk.modules.artist.domain.port.out.metrics.ArtistTractionPort;
import com.gresk.modules.artist.domain.port.out.metrics.ArtistTractionSnapshotRepository;
import com.gresk.modules.artist.domain.port.out.profile.ArtistRepository;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;

/** Llama a Bandsintown fuera de cualquier transacción y guarda cada artista por separado: si uno falla, los demás siguen. */
@Slf4j
@Service
@RequiredArgsConstructor
public class CollectArtistTractionService implements CollectArtistTractionUseCase {

    private final ArtistRepository artists;
    private final ArtistTractionPort bandsintown;
    private final ArtistTractionSnapshotRepository snapshots;

    @Override
    public void execute() {
        LocalDate today = SnapshotDates.today();
        int saved = 0;
        for (ArtistId id : artists.findAllIds()) {
            try {
                if (collect(id, today)) saved++;
            } catch (RuntimeException e) {   // un artista con problemas no para el resto
                log.warn("Could not collect Bandsintown traction for artist {}", id.value(), e);
            }
        }
        log.info("Bandsintown traction collected for {} artist(s)", saved);
    }

    private boolean collect(ArtistId id, LocalDate today) {
        if (snapshots.existsFor(id, today)) return false;
        Optional<ArtistTractionReading> reading = artists.findById(id)
                .flatMap(artist -> bandsintown.fetchTraction(artist.getName().value()));
        reading.ifPresent(traction -> snapshots.save(ArtistTractionSnapshot.of(id, today, traction)));
        return reading.isPresent();
    }
}
