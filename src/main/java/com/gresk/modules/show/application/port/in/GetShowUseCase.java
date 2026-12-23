package com.gresk.modules.show.application.port.in;

import com.gresk.modules.show.domain.model.Show;

import java.util.UUID;

/** Una producción de la promotora. */
public interface GetShowUseCase {
    Show execute(UUID showId, UUID promoterId);
}
