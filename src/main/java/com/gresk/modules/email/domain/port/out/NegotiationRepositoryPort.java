package com.gresk.modules.email.domain.port.out;

import com.gresk.modules.email.domain.model.ThreadNegotiation;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NegotiationRepositoryPort {
    ThreadNegotiation           save(ThreadNegotiation negotiation);
    Optional<ThreadNegotiation> findByThread(PromoterId promoterId, String threadId);

    /** Negociaciones de los hilos con algún email vinculado a la producción, la más reciente primero. */
    List<ThreadNegotiation>     findByShowId(UUID showId, PromoterId promoterId);
}
