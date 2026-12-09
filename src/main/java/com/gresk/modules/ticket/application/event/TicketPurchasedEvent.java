package com.gresk.modules.ticket.application.event;

import org.springframework.context.ApplicationEvent;

import java.util.UUID;

/**
 * {@code referralRecommendationId} es nullable y opaco: ticket no conoce
 * ni valida qué es una "recomendación" — solo la reenvía para que el
 * módulo tastemaker (el consumidor, vía un listener {@code @Async})
 * resuelva la atribución de venta sin que ticket dependa de tastemaker.
 */
public class TicketPurchasedEvent extends ApplicationEvent {

    private final UUID ticketId;
    private final UUID userId;
    private final UUID eventId;
    private final UUID referralRecommendationId;

    public TicketPurchasedEvent(Object source, UUID ticketId, UUID userId, UUID eventId,
                                 UUID referralRecommendationId) {
        super(source);
        this.ticketId = ticketId;
        this.userId = userId;
        this.eventId = eventId;
        this.referralRecommendationId = referralRecommendationId;
    }

    public UUID getTicketId() { return ticketId; }
    public UUID getUserId() { return userId; }
    public UUID getEventId() { return eventId; }
    public UUID getReferralRecommendationId() { return referralRecommendationId; }
}
