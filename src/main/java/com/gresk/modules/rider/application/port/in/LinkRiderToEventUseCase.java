package com.gresk.modules.rider.application.port.in;

import com.gresk.modules.rider.domain.model.EventRiderChecklist;

import java.util.UUID;

/** Crea el checklist de un concierto propio a partir de un rider listo. */
public interface LinkRiderToEventUseCase {

    EventRiderChecklist execute(UUID eventId, UUID riderId, UUID promoterId);
}
