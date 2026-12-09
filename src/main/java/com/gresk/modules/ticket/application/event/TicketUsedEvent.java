package com.gresk.modules.ticket.application.event;

import org.springframework.context.ApplicationEvent;

import java.util.UUID;

public class TicketUsedEvent extends ApplicationEvent {

    private final UUID ticketId;
    private final UUID userId;
    private final UUID eventId;

    public TicketUsedEvent(Object source, UUID ticketId, UUID userId, UUID eventId) {
        super(source);
        this.ticketId = ticketId;
        this.userId = userId;
        this.eventId = eventId;
    }

    public UUID getTicketId() { return ticketId; }
    public UUID getUserId() { return userId; }
    public UUID getEventId() { return eventId; }
}
