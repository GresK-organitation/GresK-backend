package com.gresk.modules.event.infrastructure.scheduling;

import com.gresk.modules.event.application.port.in.FinishPastEventsUseCase;
import lombok.RequiredArgsConstructor;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Cada 10 minutos da por terminados los conciertos que ya han pasado. Repetirlo no cambia nada: solo se tocan los que siguen a la venta. */
@Component
@RequiredArgsConstructor
public class FinishEventsScheduler {

    private final FinishPastEventsUseCase finishPastEvents;

    @Scheduled(fixedDelay = 600_000)
    @SchedulerLock(name = "event-finish-past", lockAtLeastFor = "PT30S", lockAtMostFor = "PT30M")
    public void finishPastEvents() {
        finishPastEvents.execute();
    }
}
