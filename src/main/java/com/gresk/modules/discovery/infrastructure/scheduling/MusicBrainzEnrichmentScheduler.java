package com.gresk.modules.discovery.infrastructure.scheduling;

import com.gresk.modules.discovery.application.port.in.profile.EnrichArtistsWithMusicBrainzUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
@Slf4j
public class MusicBrainzEnrichmentScheduler {

    private final EnrichArtistsWithMusicBrainzUseCase enrichArtistsWithMusicBrainzUseCase;

    @Scheduled(cron = "0 0 4 1 * *", zone = "Europe/Madrid")
    @SchedulerLock(name = "discovery-musicbrainz-enrich", lockAtLeastFor = "PT5M", lockAtMostFor = "PT12H")
    public void enrichMonthly() {
        log.info("MusicBrainz enrichment job triggered at {}", Instant.now());
        enrichArtistsWithMusicBrainzUseCase.execute();
    }
}
