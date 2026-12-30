package com.gresk.modules.expense.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * @param grossBoxOffice la taquilla con su IVA
 * @param ticketVatRate  en %
 * @param netBoxOffice   la taquilla sin IVA
 * @param invoicedIncome lo facturado a patrocinadores, barras o salas, sin IVA
 * @param closing        {@code null} si sigue abierta
 */
public record ProductionResponse(UUID id, String name, String status, Instant date, UUID eventId, int ticketsSold, int ticketsUsed,
                                 BigDecimal grossBoxOffice, BigDecimal ticketVatRate, BigDecimal netBoxOffice,
                                 BigDecimal invoicedIncome, String currency, Closing closing) {

    public record Closing(int attendance, BigDecimal revenue, BigDecimal costs, BigDecimal net, Instant closedAt) {}
}
