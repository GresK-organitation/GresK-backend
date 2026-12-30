package com.gresk.modules.expense.domain.model.valueobject;

import com.gresk.modules.finance.api.CostSubcategory;
import com.gresk.shared.domain.valueobject.Money;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Una producción y lo que ha vendido.
 *
 * @param status  el nombre de su estado, por ejemplo {@code FINALIZADO}
 * @param eventId su ficha de venta; {@code null} si aún no la tiene
 * @param grossBoxOffice con IVA
 * @param ticketVatRate  el que lleva dentro, en %; cero si aún no tiene ficha de venta
 * @param invoicedIncome lo facturado aparte de las entradas, sin IVA
 * @param closing {@code null} si sigue abierta
 */
public record Production(UUID id, String name, String status, Instant date, UUID eventId, int ticketsSold, int ticketsUsed, BigDecimal grossBoxOffice,
                         BigDecimal ticketVatRate, BigDecimal invoicedIncome, String currency, Closing closing) {

    /** Las cifras con las que se cerró. */
    public record Closing(int attendance, BigDecimal revenue, BigDecimal costs, BigDecimal net, Instant closedAt) {}

    /** La taquilla sin IVA: lo que de verdad ingresa la promotora. */
    public BigDecimal netBoxOffice() {
        return Money.of(grossBoxOffice, currency).withoutVat(ticketVatRate).amount();
    }

    /** Sobre qué va un gasto previsto como porcentaje. */
    public BigDecimal boxOfficeFor(CostSubcategory category) {
        return category.isChargedOnTicketPrice() ? grossBoxOffice : netBoxOffice();
    }

    public boolean isClosed() {
        return closing != null;
    }

    boolean isFinished() {
        return "FINALIZADO".equals(status);
    }
}
