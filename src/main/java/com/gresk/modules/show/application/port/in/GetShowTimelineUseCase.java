package com.gresk.modules.show.application.port.in;

import com.gresk.modules.show.domain.model.ShowLogEntry;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** La bitácora de una producción: lo que escribe la promotora y los cambios de estado, por orden. */
public interface GetShowTimelineUseCase {
    PageResult<ShowLogEntry> execute(UUID showId, UUID promoterId, PageQuery page);
}
