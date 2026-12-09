package com.gresk.modules.passport.application.event;

import org.springframework.context.ApplicationEvent;

import java.util.UUID;

/** Hook para consumidores futuros (ej. notificaciones push) — hoy no tiene listeners. */
public class StampEarnedEvent extends ApplicationEvent {

    private final UUID stampId;
    private final UUID userId;
    private final UUID eventId;

    public StampEarnedEvent(Object source, UUID stampId, UUID userId, UUID eventId) {
        super(source);
        this.stampId = stampId;
        this.userId = userId;
        this.eventId = eventId;
    }

    public UUID getStampId() { return stampId; }
    public UUID getUserId() { return userId; }
    public UUID getEventId() { return eventId; }
}
