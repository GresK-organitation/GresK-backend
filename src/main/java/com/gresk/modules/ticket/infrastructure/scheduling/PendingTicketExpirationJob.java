package com.gresk.modules.ticket.infrastructure.scheduling;

import com.gresk.modules.ticket.application.usecase.ExpirePendingTicketsUseCase;
import lombok.RequiredArgsConstructor;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

/** Cada minuto libera las plazas de las compras que no se han pagado a tiempo. */
@Component
@RequiredArgsConstructor
public class PendingTicketExpirationJob {

    private final ExpirePendingTicketsUseCase expirePendingTickets;

    @Scheduled(cron = "0 * * * * *", zone = "Europe/Madrid")
    @SchedulerLock(name = "expire-pending-tickets", lockAtLeastFor = "PT10S", lockAtMostFor = "PT5M")
    public void expirePendingTickets() {
        expirePendingTickets.execute(Instant.now());
    }
}
