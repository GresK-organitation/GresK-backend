package com.gresk.modules.event.infrastructure.scheduling;

import com.gresk.modules.event.application.port.in.ApplyFlashDealsUseCase;
import lombok.RequiredArgsConstructor;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Cada minuto, activa y termina las rebajas. Repetirlo no cambia nada: solo se tocan las que tienen algo pendiente. */
@Component
@RequiredArgsConstructor
public class FlashDealScheduler {

    private final ApplyFlashDealsUseCase applyFlashDeals;

    @Scheduled(fixedRate = 60_000)
    @SchedulerLock(name = "event-apply-flash-deals", lockAtLeastFor = "PT30S", lockAtMostFor = "PT5M")
    public void applyFlashDeals() {
        applyFlashDeals.execute();
    }
}
