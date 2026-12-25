package com.gresk.modules.artist.infrastructure.scheduling;

import com.gresk.modules.artist.application.port.in.metrics.CollectArtistMetricsUseCase;
import com.gresk.modules.artist.application.port.in.metrics.CollectArtistTractionUseCase;
import com.gresk.modules.artist.application.port.in.metrics.PurgeArtistSnapshotsUseCase;
import lombok.RequiredArgsConstructor;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Mide a los artistas en Spotify y Bandsintown cada tres días y borra las mediciones viejas cada mes. */
@Component
@RequiredArgsConstructor
public class ArtistMetricsScheduler {

    private final CollectArtistMetricsUseCase collectMetrics;
    private final CollectArtistTractionUseCase collectTraction;
    private final PurgeArtistSnapshotsUseCase purgeSnapshots;

    @Scheduled(cron = "0 0 3 */3 * *", zone = "Europe/Madrid")
    @SchedulerLock(name = "artist-collect-metrics", lockAtLeastFor = "PT5M", lockAtMostFor = "PT6H")
    public void collectMetrics() {
        collectMetrics.execute();
    }

    @Scheduled(cron = "0 0 5 */3 * *", zone = "Europe/Madrid")
    @SchedulerLock(name = "artist-collect-traction", lockAtLeastFor = "PT5M", lockAtMostFor = "PT6H")
    public void collectTraction() {
        collectTraction.execute();
    }

    @Scheduled(cron = "0 0 4 1 * *", zone = "Europe/Madrid")
    @SchedulerLock(name = "artist-purge-snapshots", lockAtLeastFor = "PT5M", lockAtMostFor = "PT1H")
    public void purgeSnapshots() {
        purgeSnapshots.execute();
    }
}
