package com.gresk.modules.ticket.api.event;

import java.util.UUID;

/**
 * Una entrada se ha pagado y confirmado.
 *
 * @param referralRecommendationId recomendación que llevó a la compra, o null. Ticket solo la reenvía:
 *                                 no sabe qué es ni la valida.
 */
public record TicketPurchasedEvent(UUID ticketId, UUID userId, UUID eventId, UUID referralRecommendationId) {}
