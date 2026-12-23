package com.gresk.modules.booking.infrastructure.scheduling;

import com.gresk.modules.booking.application.port.in.ExpireBookingHoldsUseCase;
import lombok.RequiredArgsConstructor;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Cada minuto, caduca las opciones vencidas. Repetirlo no cambia nada: solo se tocan las que siguen en opción. */
@Component
@RequiredArgsConstructor
public class BookingHoldScheduler {

    private final ExpireBookingHoldsUseCase expireHolds;

    @Scheduled(fixedDelay = 60_000)
    @SchedulerLock(name = "booking-expire-holds", lockAtLeastFor = "PT30S", lockAtMostFor = "PT5M")
    public void expireHolds() {
        expireHolds.execute();
    }
}
