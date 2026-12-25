package com.gresk.modules.agenda.infrastructure.scheduling;

import com.gresk.modules.agenda.application.port.in.RenewCalendarWatchesUseCase;
import com.gresk.modules.agenda.application.port.in.SyncAllCalendarsUseCase;
import lombok.RequiredArgsConstructor;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CalendarSyncScheduler {

    private final SyncAllCalendarsUseCase syncAllCalendars;
    private final RenewCalendarWatchesUseCase renewWatches;

    /** Cada 15 minutos. Es idempotente: cada cuenta sigue desde donde se quedó. */
    @Scheduled(fixedDelay = 900_000)
    @SchedulerLock(name = "calendar-poll-accounts", lockAtLeastFor = "PT5M", lockAtMostFor = "PT1H")
    public void syncAll() {
        syncAllCalendars.execute();
    }

    /** Cada hora. Es idempotente: solo toca los canales que faltan o están a punto de caducar. */
    @Scheduled(fixedDelay = 3_600_000)
    @SchedulerLock(name = "calendar-renew-watches", lockAtLeastFor = "PT30M", lockAtMostFor = "PT1H")
    public void renewWatches() {
        renewWatches.execute();
    }
}
