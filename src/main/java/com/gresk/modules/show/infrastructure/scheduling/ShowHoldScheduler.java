package com.gresk.modules.show.infrastructure.scheduling;

import com.gresk.modules.show.application.port.in.ExpireShowHoldsUseCase;
import lombok.RequiredArgsConstructor;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Cada minuto, caduca las opciones vencidas. Repetirlo no cambia nada: solo se tocan las que siguen en opción. */
@Component
@RequiredArgsConstructor
public class ShowHoldScheduler {

    private final ExpireShowHoldsUseCase expireHolds;

    @Scheduled(fixedDelay = 60_000)
    @SchedulerLock(name = "show-expire-holds", lockAtLeastFor = "PT30S", lockAtMostFor = "PT5M")
    public void expireHolds() {
        expireHolds.execute();
    }
}
