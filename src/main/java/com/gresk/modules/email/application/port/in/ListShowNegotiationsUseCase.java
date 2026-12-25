package com.gresk.modules.email.application.port.in;

import com.gresk.modules.email.domain.model.ThreadNegotiation;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** Las negociaciones de una producción, una por conversación, la más reciente primero. */
public interface ListShowNegotiationsUseCase {

    PageResult<ThreadNegotiation> execute(UUID showId, UUID promoterId, PageQuery page);
}
