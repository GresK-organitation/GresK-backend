package com.gresk.modules.ticket.api;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Lo que otros módulos pueden consultar de las entradas. Vendida = pagada y no anulada, usada o no. */
public interface TicketApi {

    /** Una entrada vendida. Las pendientes de pago y las canceladas no cuentan. */
    Optional<TicketView> findSold(UUID ticketId);

    /** Las entradas vendidas a una persona, la última compra primero. */
    List<TicketView> findSoldTo(UUID userId);

    /** Quién ha entrado de verdad en un evento: las personas con la entrada escaneada en la puerta. */
    List<UUID> findAttendees(UUID eventId);

    /** Lo vendido de cada evento. Los que no han vendido nada aparecen a cero. */
    Map<UUID, TicketSalesView> getSales(Collection<UUID> eventIds);
}
