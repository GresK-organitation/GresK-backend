package com.gresk.modules.ticket.application.command;

import java.util.UUID;

/**
 * @param referralRecommendationId recomendación que originó la compra, o {@code null}. Ticket no sabe qué es: solo la reenvía en
 *                                 {@link com.gresk.modules.ticket.api.event.TicketPurchasedEvent}.
 */
public record PurchaseTicketCommand(UUID userId, UUID eventId, UUID referralRecommendationId) {}
