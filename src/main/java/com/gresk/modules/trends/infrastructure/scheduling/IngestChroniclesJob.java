package com.gresk.modules.trends.infrastructure.scheduling;

import com.gresk.modules.trends.application.port.in.IngestChroniclesUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Trae las crónicas nuevas de los medios aprobados. */
@Slf4j
@Component
@RequiredArgsConstructor
public class IngestChroniclesJob {

    private final IngestChroniclesUseCase ingestChronicles;

    @Scheduled(fixedDelayString = "${gresk.trends.feeds.polling-interval-ms:1800000}")
    @SchedulerLock(name = "trends-ingest-chronicles", lockAtLeastFor = "PT5M", lockAtMostFor = "PT1H")
    public void run() {
        int published = ingestChronicles.execute();
        if (published > 0) log.info("{} crónicas nuevas", published);
    }
}
