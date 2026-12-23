package com.gresk.modules.artist.application.usecase.metrics;

import com.gresk.modules.artist.application.port.in.metrics.PurgeArtistSnapshotsUseCase;
import com.gresk.modules.artist.domain.port.out.metrics.ArtistMetricsSnapshotRepository;
import com.gresk.modules.artist.domain.port.out.metrics.ArtistTractionSnapshotRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PurgeArtistSnapshotsService implements PurgeArtistSnapshotsUseCase {

    private static final int RETENTION_DAYS = 365;

    private final ArtistMetricsSnapshotRepository metrics;
    private final ArtistTractionSnapshotRepository traction;

    @Override
    public void execute() {
        LocalDate cutoff = SnapshotDates.today().minusDays(RETENTION_DAYS);
        log.info("Purged {} Spotify and {} Bandsintown snapshot(s) older than {}", metrics.deleteOlderThan(cutoff),
                traction.deleteOlderThan(cutoff), cutoff);
    }
}
