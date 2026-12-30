package com.gresk.modules.passport.infrastructure.event;

import com.gresk.modules.passport.application.command.RegisterCheckInCommand;
import com.gresk.modules.passport.application.port.in.RegisterCheckInUseCase;
import com.gresk.modules.ticket.api.event.TicketUsedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/** Sella el pasaporte cuando la entrada ya ha quedado como usada. Si falla, el escaneo sigue siendo válido. */
@Component
@RequiredArgsConstructor
public class PassportModuleEventListener {

    private final RegisterCheckInUseCase registerCheckIn;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void on(TicketUsedEvent event) {
        registerCheckIn.execute(new RegisterCheckInCommand(event.userId(), event.ticketId(), event.eventId()));
    }
}
