package com.gresk.modules.show.application.port.in;

import com.gresk.modules.show.domain.model.Show;

import java.util.UUID;

/** Marca que el concierto ha terminado. */
public interface FinishShowUseCase {
    Show execute(UUID showId, UUID promoterId);
}
