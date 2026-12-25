package com.gresk.modules.rider.application.port.in;

import com.gresk.modules.rider.domain.model.Rider;

import java.util.UUID;

/** Retira un rider de las listas, o lo devuelve. */
public interface ArchiveRiderUseCase {

    /** @param archived {@code false} para recuperarlo */
    Rider execute(UUID riderId, UUID promoterId, boolean archived);
}
