package com.gresk.modules.event.api.event;

import java.util.UUID;

/** Un concierto se ha cancelado: ya no se venden entradas y las vendidas hay que devolverlas. */
public record EventCancelledEvent(UUID eventId, UUID promoterId) {}
