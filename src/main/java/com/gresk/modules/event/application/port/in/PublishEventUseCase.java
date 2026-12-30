package com.gresk.modules.event.application.port.in;

import com.gresk.modules.event.application.dto.EventDetails;

import java.util.UUID;

/** Abre la venta, activa la rebaja si estaba preparada y suma un concierto a cada artista del cartel. */
public interface PublishEventUseCase {

    EventDetails execute(UUID eventId, UUID promoterId);
}
