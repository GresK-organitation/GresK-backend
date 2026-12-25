package com.gresk.modules.overview.application.port.in;

import com.gresk.modules.overview.domain.model.ShowOverview;

import java.util.UUID;

/** El expediente de una producción y lo que le falta para dar el siguiente paso. */
public interface GetShowOverviewUseCase {

    /** @throws com.gresk.shared.domain.exception.NotFoundException {@code SHOW_NOT_FOUND} si no existe o es de otra promotora */
    ShowOverview execute(UUID showId, UUID promoterId);
}
