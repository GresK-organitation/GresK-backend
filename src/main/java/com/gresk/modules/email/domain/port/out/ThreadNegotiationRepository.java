package com.gresk.modules.email.domain.port.out;

import com.gresk.modules.email.domain.model.ThreadNegotiation;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;

import java.util.Optional;
import java.util.UUID;

public interface ThreadNegotiationRepository {

    ThreadNegotiation save(ThreadNegotiation negotiation);

    Optional<ThreadNegotiation> findByThread(PromoterId promoterId, String threadId);

    /** Las de los hilos con algún correo de la producción, la más reciente primero. */
    PageResult<ThreadNegotiation> findPageByShow(UUID showId, PromoterId promoterId, PageQuery page);
}
