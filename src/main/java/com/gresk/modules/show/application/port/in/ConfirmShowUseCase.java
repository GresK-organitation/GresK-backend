package com.gresk.modules.show.application.port.in;

import com.gresk.modules.show.domain.model.Show;

import java.util.UUID;

/** Confirma una producción con fecha y con un recinto que Gresk ya haya verificado. */
public interface ConfirmShowUseCase {
    Show execute(UUID showId, UUID promoterId);
}
