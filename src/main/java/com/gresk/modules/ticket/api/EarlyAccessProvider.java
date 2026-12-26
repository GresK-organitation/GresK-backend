package com.gresk.modules.ticket.api;

import java.util.UUID;

/**
 * La venta anticipada de un concierto. La implementa {@code passport}, que lleva los niveles y los canjes: así {@code ticket} no
 * depende de {@code passport}, que ya depende de él.
 */
public interface EarlyAccessProvider {

    /** Si esa persona puede comprar ahora: el concierto no tiene acceso anticipado activo, o lo ha canjeado. */
    boolean canBuy(UUID userId, UUID eventId);
}
