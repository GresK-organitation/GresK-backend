package com.gresk.modules.ticket.api;

import java.util.Optional;
import java.util.UUID;

/** Lo que otros módulos pueden consultar de las entradas. */
public interface TicketApi {

    /** Una entrada pagada y no anulada, usada o no. Las pendientes de pago y las canceladas no cuentan. */
    Optional<TicketView> findSold(UUID ticketId);
}
