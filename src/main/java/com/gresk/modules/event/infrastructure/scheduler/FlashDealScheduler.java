package com.gresk.modules.event.infrastructure.scheduler;

import com.gresk.modules.event.application.usecase.ApplyFlashDealsUseCase;
import lombok.RequiredArgsConstructor;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Disparador de la tarea periódica del flash deal.
 *
 * Responsabilidad única: invocar ApplyFlashDealsUseCase cada minuto.
 * No contiene lógica de negocio — delega completamente en la capa de aplicación.
 *
 * fixedRate = 60_000 ms (1 min): se dispara cada minuto desde el arranque
 * de la aplicación, independientemente de cuánto tarde la ejecución anterior.
 */
@Component
@RequiredArgsConstructor
public class FlashDealScheduler {

    private final ApplyFlashDealsUseCase applyFlashDealsUseCase;

    @Scheduled(fixedRate = 60_000)
    @SchedulerLock(name = "event-apply-flash-deals", lockAtLeastFor = "PT30S", lockAtMostFor = "PT5M")
    public void applyFlashDeals() {
        applyFlashDealsUseCase.execute();
    }
}
