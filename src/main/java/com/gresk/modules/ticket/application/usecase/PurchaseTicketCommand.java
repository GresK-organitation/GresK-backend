package com.gresk.modules.ticket.application.usecase;

/**
 * @param referralRecommendationId id opaco (nullable) de una recomendación de tastemaker que originó
 *                                 la compra — ticket no conoce ni valida su significado, solo lo
 *                                 reenvía en {@link com.gresk.modules.ticket.application.event.TicketPurchasedEvent}
 *                                 para que el módulo tastemaker (el consumidor) resuelva la atribución.
 */
public record PurchaseTicketCommand(String userId, String eventId, String referralRecommendationId) {
}
