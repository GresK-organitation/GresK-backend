package com.gresk.modules.rider.infrastructure.scheduling;

import com.gresk.modules.rider.application.port.in.SendRiderAlertsUseCase;
import lombok.RequiredArgsConstructor;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Cada hora. Repetirlo no vuelve a avisar: cada checklist queda marcado al avisar de él. */
@Component
@RequiredArgsConstructor
public class RiderAlertScheduler {

    private final SendRiderAlertsUseCase sendAlerts;

    @Scheduled(fixedDelay = 3_600_000)
    @SchedulerLock(name = "rider-alerts", lockAtLeastFor = "PT30M", lockAtMostFor = "PT50M")
    public void sendAlerts() {
        sendAlerts.execute();
    }
}
