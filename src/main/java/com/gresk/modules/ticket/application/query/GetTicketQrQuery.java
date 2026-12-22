package com.gresk.modules.ticket.application.query;

import java.util.UUID;

public record GetTicketQrQuery(UUID ticketId, UUID userId) {}
