package com.gresk.modules.show.infrastructure.persistence.adapter;

import com.gresk.modules.show.domain.model.Show;
import com.gresk.modules.show.domain.model.ShowId;
import com.gresk.modules.show.domain.model.ShowStatus;
import com.gresk.modules.show.domain.port.out.ShowRepository;
import com.gresk.modules.show.infrastructure.persistence.entity.ShowEntity;
import com.gresk.modules.show.infrastructure.persistence.mapper.ShowEntityMapper;
import com.gresk.modules.show.infrastructure.persistence.repository.ShowJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.infrastructure.persistence.Pages;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShowPersistenceAdapter implements ShowRepository {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Order.desc("createdAt"), Sort.Order.asc("id"));

    private final ShowJpaRepository jpa;
    private final ShowEntityMapper mapper;

    @Override
    @Transactional
    public Show save(Show show) {
        ShowEntity changed = mapper.toEntity(show);
        ShowEntity saved = jpa.findById(changed.getId()).orElseGet(() -> jpa.save(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Show> findById(ShowId id) {
        return jpa.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    public Optional<Show> findByIdAndPromoter(ShowId id, PromoterId promoterId) {
        return jpa.findByIdAndPromoterId(id.value(), promoterId.value()).map(mapper::toDomain);
    }

    @Override
    public Optional<Show> findByEventAndPromoter(UUID eventId, PromoterId promoterId) {
        return jpa.findFirstByLinkedMarketplaceEventIdAndPromoterIdOrderByCreatedAt(eventId, promoterId.value()).map(mapper::toDomain);
    }

    @Override
    public PageResult<Show> findByPromoter(PromoterId promoterId, ShowStatus status, PageQuery page) {
        Pageable pageable = Pages.toPageable(page, NEWEST_FIRST);
        Page<ShowEntity> found = status == null ? jpa.findByPromoterId(promoterId.value(), pageable)
                : jpa.findByPromoterIdAndStatus(promoterId.value(), status, pageable);
        return Pages.toResult(found, page, mapper::toDomain);
    }

    @Override
    public List<ShowId> findWithHoldExpired(Instant now) {
        return jpa.findIdsWithHoldExpired(now).stream().map(ShowId::new).toList();
    }
}
