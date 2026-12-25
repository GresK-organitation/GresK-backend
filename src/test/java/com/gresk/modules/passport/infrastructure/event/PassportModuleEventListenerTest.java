package com.gresk.modules.passport.infrastructure.event;

import com.gresk.modules.passport.application.command.RegisterCheckInCommand;
import com.gresk.modules.passport.application.port.in.RegisterCheckInUseCase;
import com.gresk.modules.ticket.api.event.TicketUsedEvent;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class PassportModuleEventListenerTest {

    @Test
    void unaEntradaUsadaSellaElPasaporteDeSuDueno() {
        RegisterCheckInUseCase registerCheckIn = mock(RegisterCheckInUseCase.class);
        UUID ticket = UUID.randomUUID();
        UUID user = UUID.randomUUID();
        UUID event = UUID.randomUUID();

        new PassportModuleEventListener(registerCheckIn).on(new TicketUsedEvent(ticket, user, event));

        verify(registerCheckIn).execute(new RegisterCheckInCommand(user, ticket, event));
    }
}
