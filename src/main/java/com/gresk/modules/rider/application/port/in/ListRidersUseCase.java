package com.gresk.modules.rider.application.port.in;

import com.gresk.modules.rider.domain.model.Rider;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** Los riders de la promotora, el último actualizado primero, archivados incluidos. */
public interface ListRidersUseCase {

    /** @param artistId de quién; {@code null} para los de todos sus artistas */
    PageResult<Rider> execute(UUID promoterId, UUID artistId, PageQuery page);
}
