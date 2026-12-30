package com.gresk.modules.rider.application.port.in;

import com.gresk.modules.rider.domain.model.Rider;

import java.util.UUID;

/** Copia un rider en un borrador nuevo. */
public interface CloneRiderUseCase {

    Rider execute(UUID riderId, UUID promoterId);
}
