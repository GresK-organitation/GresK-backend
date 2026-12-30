package com.gresk.modules.ticket.api;

import java.util.UUID;

/** @param used si ya se ha escaneado en la puerta */
public record TicketView(UUID id, UUID userId, UUID eventId, boolean used) {}
