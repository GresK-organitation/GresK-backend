package com.gresk.modules.expense.domain.model.valueobject;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Una producción y lo que ha vendido.
 *
 * @param status  el nombre de su estado, por ejemplo {@code FINALIZADO}
 * @param eventId su ficha de venta; {@code null} si aún no la tiene
 * @param closing {@code null} si sigue abierta
 */
public record Production(UUID id, String name, String status, Instant date, UUID eventId, int ticketsSold, int ticketsUsed, BigDecimal grossBoxOffice,
                         String currency, Closing closing) {

    /** Las cifras con las que se cerró. */
    public record Closing(int attendance, BigDecimal revenue, BigDecimal costs, BigDecimal net, Instant closedAt) {}

    public boolean isClosed() {
        return closing != null;
    }

    boolean isFinished() {
        return "FINALIZADO".equals(status);
    }
}
