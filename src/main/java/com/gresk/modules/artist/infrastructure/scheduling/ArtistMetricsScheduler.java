package com.gresk.modules.artist.infrastructure.scheduling;

import com.gresk.modules.artist.application.port.in.metrics.CollectArtistMetricsUseCase;
import com.gresk.modules.artist.domain.model.profile.Artist;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Disparador del job periódico de métricas de artistas.
 *
 * Responsabilidad única: invocar CollectArtistMetricsUseCase según el cron configurado.
 * No contiene lógica de negocio — delega completamente en la capa de aplicación.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ArtistMetricsScheduler {

    private static final int RETENTION_DAYS = 365;

    private final CollectArtistMetricsUseCase collectArtistMetrics;

    @Scheduled(cron = "0 0 3 */3 * *", zone = "Europe/Madrid")
    @SchedulerLock(name = "artist-collect-metrics", lockAtLeastFor = "PT5M", lockAtMostFor = "PT6H")
    public void collectMetrics() {
        log.info("Artist metrics snapshot job triggered at {}", Instant.now());
        collectArtistMetrics.collectMetrics();
    }

    @Scheduled(cron = "0 0 4 1 * *", zone = "Europe/Madrid")
    @SchedulerLock(name = "artist-purge-metrics", lockAtLeastFor = "PT5M", lockAtMostFor = "PT1H")
    public void purgeOldMetrics() {
        log.info("Artist metrics purge job triggered at {}", Instant.now());
        collectArtistMetrics.purgeOlderThan(RETENTION_DAYS);
    }
}
