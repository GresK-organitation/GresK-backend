package com.gresk.modules.email.infrastructure.persistence.adapter;

import com.gresk.modules.email.domain.model.ThreadNegotiation;
import com.gresk.modules.email.domain.port.out.ThreadNegotiationRepository;
import com.gresk.modules.email.infrastructure.persistence.entity.ThreadNegotiationEntity;
import com.gresk.modules.email.infrastructure.persistence.mapper.ThreadNegotiationEntityMapper;
import com.gresk.modules.email.infrastructure.persistence.repository.ThreadNegotiationJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.infrastructure.persistence.Pages;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ThreadNegotiationPersistenceAdapter implements ThreadNegotiationRepository {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Order.desc("updatedAt"), Sort.Order.desc("id"));

    private final ThreadNegotiationJpaRepository jpa;
    private final ThreadNegotiationEntityMapper mapper;

    @Override
    @Transactional
    public ThreadNegotiation save(ThreadNegotiation negotiation) {
        ThreadNegotiationEntity changed = mapper.toEntity(negotiation);
        ThreadNegotiationEntity saved = jpa.findById(changed.getId()).orElseGet(() -> jpa.save(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<ThreadNegotiation> findByThread(PromoterId promoterId, String threadId) {
        return jpa.findByPromoterIdAndThreadId(promoterId.value(), threadId).map(mapper::toDomain);
    }

    @Override
    public PageResult<ThreadNegotiation> findPageByShow(UUID showId, PromoterId promoterId, PageQuery page) {
        return Pages.toResult(jpa.findByShow(showId, promoterId.value(), Pages.toPageable(page, NEWEST_FIRST)), page, mapper::toDomain);
    }
}
