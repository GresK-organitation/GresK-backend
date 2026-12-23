package com.gresk.modules.rider.application.port.in;

import com.gresk.modules.rider.domain.model.EventRiderChecklist;

import java.util.UUID;

/** Pone al día el checklist con su rider, o lo cambia por otro, sin perder lo confirmado que no ha cambiado. */
public interface UpdateChecklistUseCase {

    /** @param riderId el rider nuevo; {@code null} para seguir con el que tiene */
    EventRiderChecklist execute(UUID eventId, UUID riderId, UUID promoterId);
}
