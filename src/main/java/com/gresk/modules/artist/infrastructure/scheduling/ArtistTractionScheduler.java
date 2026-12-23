package com.gresk.modules.artist.infrastructure.scheduling;

import com.gresk.modules.artist.application.port.in.metrics.CollectArtistTractionUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Calcado de ArtistMetricsScheduler, cada 3 días. */
@Component
@RequiredArgsConstructor
@Slf4j
public class ArtistTractionScheduler {

    private static final int RETENTION_DAYS = 365;

    private final CollectArtistTractionUseCase collectTraction;

    @Scheduled(cron = "0 0 5 */3 * *", zone = "Europe/Madrid")
    @SchedulerLock(name = "artist-collect-traction", lockAtLeastFor = "PT5M", lockAtMostFor = "PT6H")
    public void collectTraction() {
        log.info("Bandsintown traction snapshot job triggered");
        collectTraction.execute();
    }

    @Scheduled(cron = "0 30 4 1 * *", zone = "Europe/Madrid")
    @SchedulerLock(name = "artist-purge-traction", lockAtLeastFor = "PT5M", lockAtMostFor = "PT1H")
    public void purgeOldSnapshots() {
        log.info("Bandsintown traction purge job triggered");
        collectTraction.purgeOlderThan(RETENTION_DAYS);
    }
}
