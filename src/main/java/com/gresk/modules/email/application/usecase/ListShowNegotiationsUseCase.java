package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.domain.exception.ShowNotOwnedException;
import com.gresk.modules.email.domain.model.ThreadNegotiation;
import com.gresk.modules.email.domain.port.out.NegotiationRepositoryPort;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.shared.domain.port.out.ShowEventLookupPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/** Negociaciones de los hilos de una producción. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListShowNegotiationsUseCase {

    private final NegotiationRepositoryPort repository;
    private final ShowEventLookupPort       lookup;

    public List<ThreadNegotiation> execute(UUID showId, UUID promoterId) {
        lookup.findShow(showId, promoterId).orElseThrow(() -> new ShowNotOwnedException(showId));
        return repository.findByShowId(showId, PromoterId.of(promoterId));
    }
}
