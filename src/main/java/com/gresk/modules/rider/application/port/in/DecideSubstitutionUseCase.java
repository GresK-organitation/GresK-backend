package com.gresk.modules.rider.application.port.in;

import com.gresk.modules.rider.domain.model.Rider;

import java.util.UUID;

/** Aprueba o rechaza la alternativa propuesta para un ítem. */
public interface DecideSubstitutionUseCase {

    Rider execute(UUID riderId, UUID promoterId, UUID itemId, boolean approve);
}
