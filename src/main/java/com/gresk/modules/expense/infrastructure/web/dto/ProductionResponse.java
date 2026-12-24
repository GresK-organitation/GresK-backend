package com.gresk.modules.expense.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** @param closing {@code null} si sigue abierta */
public record ProductionResponse(UUID id, String name, String status, Instant date, UUID eventId, int ticketsSold, int ticketsUsed,
                                 BigDecimal grossBoxOffice, String currency, Closing closing) {

    public record Closing(int attendance, BigDecimal revenue, BigDecimal costs, BigDecimal net, Instant closedAt) {}
}
