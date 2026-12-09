package com.gresk.modules.passport.infrastructure.event;

import com.gresk.modules.passport.application.command.RegisterCheckInCommand;
import com.gresk.modules.passport.application.usecase.RegisterCheckInService;
import com.gresk.modules.ticket.application.event.TicketUsedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PassportModuleEventListener {

    private final RegisterCheckInService registerCheckInService;

    @EventListener
    public void on(TicketUsedEvent event) {
        registerCheckInService.handle(new RegisterCheckInCommand(
                event.getUserId(), event.getTicketId(), event.getEventId()));
    }
}
