package com.gresk.modules.show.api;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Una producción, en lo que importa para sus cuentas.
 *
 * @param status  el nombre de su estado, por ejemplo {@code FINALIZADO}
 * @param date    {@code null} si no tiene
 * @param eventId su ficha de venta; {@code null} si aún no la tiene
 * @param closing {@code null} si no se ha liquidado
 */
public record ShowFinancesView(UUID id, String name, String status, Instant date, UUID eventId, Closing closing) {

    /** Las cifras con las que se cerró. */
    public record Closing(int attendance, BigDecimal revenue, BigDecimal costs, BigDecimal net, Instant closedAt) {}
}
