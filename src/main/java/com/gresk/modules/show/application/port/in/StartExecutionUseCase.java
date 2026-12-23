package com.gresk.modules.show.application.port.in;

import com.gresk.modules.show.domain.model.Show;

import java.util.UUID;

/** Marca que ha empezado el día del concierto. */
public interface StartExecutionUseCase {
    Show execute(UUID showId, UUID promoterId);
}
