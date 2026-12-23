package com.gresk.modules.artist.application.usecase.metrics;

import com.gresk.modules.artist.application.port.in.metrics.CollectArtistTractionUseCase;
import com.gresk.modules.artist.domain.model.metrics.ArtistTractionReading;
import com.gresk.modules.artist.domain.model.metrics.ArtistTractionSnapshot;
import com.gresk.modules.artist.domain.model.profile.Artist;
import com.gresk.modules.artist.domain.port.out.metrics.ArtistTractionPort;
import com.gresk.modules.artist.domain.port.out.metrics.ArtistTractionSnapshotRepository;
import com.gresk.modules.artist.domain.port.out.profile.ArtistRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CollectArtistTractionService implements CollectArtistTractionUseCase {

    private final ArtistRepository                 artistRepository;
    private final ArtistTractionPort         bandsintownPort;
    private final ArtistTractionSnapshotRepository  snapshotRepository;

    @Override
    @Transactional
    public void execute() {
        List<Artist> artists = artistRepository.findAll();
        log.info("Bandsintown traction collection: {} artist(s)", artists.size());

        for (Artist artist : artists) {
            try {
                Optional<ArtistTractionReading> traction = bandsintownPort.fetchTraction(artist.getName().value());
                traction.ifPresent(dto -> snapshotRepository.save(
                        ArtistTractionSnapshot.create(artist.getId(), dto.followers(), dto.upcomingShows(), null)));
            } catch (Exception e) {
                log.error("Failed to collect Bandsintown traction for artist {}: {}",
                        artist.getId().value(), e.getMessage());
            }
        }
    }

    @Override
    @Transactional
    public void purgeOlderThan(int retentionDays) {
        snapshotRepository.deleteOlderThan(LocalDate.now().minusDays(retentionDays));
    }
}
