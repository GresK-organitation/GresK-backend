package com.gresk.modules.account.infrastructure.scheduling;

import com.gresk.modules.account.application.usecase.PurgeExpiredSessionsUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

/** Cada noche borra las sesiones caducadas. */
@Slf4j
@Component
@RequiredArgsConstructor
public class ExpiredSessionsJob {

    private final PurgeExpiredSessionsUseCase purgeExpiredSessions;

    @Scheduled(cron = "0 15 4 * * *", zone = "Europe/Madrid")
    @SchedulerLock(name = "purge-expired-sessions", lockAtLeastFor = "PT1M", lockAtMostFor = "PT15M")
    public void purge() {
        log.info("Sesiones caducadas borradas: {}", purgeExpiredSessions.execute(Instant.now()));
    }
}
