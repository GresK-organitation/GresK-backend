package com.gresk.modules.logistics.infrastructure.scheduling;

import com.gresk.modules.logistics.application.port.in.PurgeTravelNeedsUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;

/** Cada noche borra las necesidades de los viajeros de giras acabadas hace 30 días. */
@Slf4j
@Component
@RequiredArgsConstructor
public class TravelNeedsPurgeJob {

    private static final String ZONE = "Europe/Madrid";

    private final PurgeTravelNeedsUseCase purgeTravelNeeds;

    @Scheduled(cron = "0 30 4 * * *", zone = ZONE)
    @SchedulerLock(name = "purge-travel-needs", lockAtLeastFor = "PT1M", lockAtMostFor = "PT15M")
    public void purge() {
        log.info("Necesidades de viajeros borradas: {}", purgeTravelNeeds.execute(LocalDate.now(ZoneId.of(ZONE))));
    }
}
