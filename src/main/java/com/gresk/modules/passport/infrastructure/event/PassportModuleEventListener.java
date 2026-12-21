package com.gresk.modules.passport.infrastructure.event;

import com.gresk.modules.passport.application.command.RegisterCheckInCommand;
import com.gresk.modules.passport.application.usecase.RegisterCheckInService;
import com.gresk.modules.ticket.api.event.TicketUsedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Sella el pasaporte cuando la entrada ya ha quedado como usada. Si falla, el escaneo sigue siendo
 * válido. Repetir el evento no duplica el sello (uno por entrada).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PassportModuleEventListener {

    private final RegisterCheckInService registerCheckInService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void on(TicketUsedEvent event) {
        try {
            registerCheckInService.handle(new RegisterCheckInCommand(
                    event.userId(), event.ticketId(), event.eventId()));
        } catch (RuntimeException e) {
            log.error("No se ha podido sellar el pasaporte de {} por la entrada {}",
                    event.userId(), event.ticketId(), e);
        }
    }
}
