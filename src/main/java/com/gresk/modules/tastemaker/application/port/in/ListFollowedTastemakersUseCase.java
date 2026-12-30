package com.gresk.modules.tastemaker.application.port.in;

import com.gresk.modules.tastemaker.domain.model.TastemakerId;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** Un fan consulta a qué creadores sigue. */
public interface ListFollowedTastemakersUseCase {

    PageResult<TastemakerId> execute(UUID userId, PageQuery page);
}
