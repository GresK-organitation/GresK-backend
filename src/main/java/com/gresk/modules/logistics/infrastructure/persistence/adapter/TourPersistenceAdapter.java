package com.gresk.modules.logistics.infrastructure.persistence.adapter;

import com.gresk.modules.logistics.domain.model.Tour;
import com.gresk.modules.logistics.domain.model.TourId;
import com.gresk.modules.logistics.domain.model.TourStatus;
import com.gresk.modules.logistics.domain.port.out.TourRepository;
import com.gresk.modules.logistics.infrastructure.persistence.entity.TourEntity;
import com.gresk.modules.logistics.infrastructure.persistence.mapper.TourEntityMapper;
import com.gresk.modules.logistics.infrastructure.persistence.repository.TourJpaRepository;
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

import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TourPersistenceAdapter implements TourRepository {

    private static final Sort LAST_TO_START_FIRST = Sort.by(Sort.Direction.DESC, "startDate", "id");

    private final TourJpaRepository jpa;
    private final TourEntityMapper mapper;

    @Override
    @Transactional
    public Tour save(Tour tour) {
        TourEntity changed = mapper.toEntity(tour);
        TourEntity saved = jpa.findById(changed.getId()).orElseGet(() -> jpa.save(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Tour> findById(TourId id, PromoterId promoterId) {
        return jpa.findByIdAndPromoterId(id.value(), promoterId.value()).map(mapper::toDomain);
    }

    @Override
    public PageResult<Tour> findPage(PromoterId promoterId, TourStatus status, PageQuery page) {
        Pageable pageable = Pages.toPageable(page, LAST_TO_START_FIRST);
        Page<TourEntity> found = status == null
                ? jpa.findByPromoterId(promoterId.value(), pageable)
                : jpa.findByPromoterIdAndStatus(promoterId.value(), status, pageable);
        return Pages.toResult(found, page, mapper::toDomain);
    }
}
