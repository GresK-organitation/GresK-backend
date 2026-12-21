package com.gresk.modules.ticket.infrastructure.web.dto;

/** @param paymentMode {@code SIMULATED} si no se ha cobrado dinero de verdad, {@code LIVE} si sí */
public record PurchaseTicketResponse(
        String id,
        String eventId,
        String status,
        String qrCode,
        String purchasedAt,
        String paymentMode
) {
}
