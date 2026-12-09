package com.gresk.modules.email.infrastructure.persistence.adapter;

import com.gresk.modules.email.domain.model.ThreadNegotiation;
import com.gresk.modules.email.domain.port.out.NegotiationRepositoryPort;
import com.gresk.modules.email.infrastructure.persistence.mapper.ThreadNegotiationMapper;
import com.gresk.modules.email.infrastructure.persistence.repository.ThreadNegotiationJpaRepository;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JpaNegotiationRepositoryAdapter implements NegotiationRepositoryPort {

    private final ThreadNegotiationJpaRepository repo;
    private final ThreadNegotiationMapper        mapper;

    @Override
    @Transactional
    public ThreadNegotiation save(ThreadNegotiation negotiation) {
        return mapper.toDomain(repo.save(mapper.toEntity(negotiation)));
    }

    @Override
    public Optional<ThreadNegotiation> findByThread(PromoterId promoterId, String threadId) {
        return repo.findByPromoterIdAndThreadIdExternal(promoterId.value(), threadId).map(mapper::toDomain);
    }

    @Override
    public List<ThreadNegotiation> findByShowId(UUID showId, PromoterId promoterId) {
        return repo.findByShow(showId, promoterId.value()).stream().map(mapper::toDomain).toList();
    }
}
