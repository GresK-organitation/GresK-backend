package com.gresk.modules.ticket.api.event;

import java.util.UUID;

/** Una entrada se ha escaneado en la puerta. */
public record TicketUsedEvent(UUID ticketId, UUID userId, UUID eventId) {}
