package com.gresk.modules.rider.infrastructure.persistence.adapter;

import com.gresk.modules.rider.domain.model.AlertId;
import com.gresk.modules.rider.domain.model.RiderAlert;
import com.gresk.modules.rider.domain.port.out.RiderAlertRepository;
import com.gresk.modules.rider.infrastructure.persistence.entity.RiderAlertEntity;
import com.gresk.modules.rider.infrastructure.persistence.mapper.RiderAlertEntityMapper;
import com.gresk.modules.rider.infrastructure.persistence.repository.RiderAlertJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.infrastructure.persistence.Pages;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RiderAlertPersistenceAdapter implements RiderAlertRepository {

    private static final Sort LAST_FIRST = Sort.by(Sort.Direction.DESC, "createdAt", "id");

    private final RiderAlertJpaRepository jpa;
    private final RiderAlertEntityMapper mapper;

    @Override
    @Transactional
    public RiderAlert save(RiderAlert alert) {
        RiderAlertEntity changed = mapper.toEntity(alert);
        RiderAlertEntity saved = jpa.findById(changed.getId()).orElseGet(() -> jpa.save(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<RiderAlert> findByIdAndPromoter(AlertId id, PromoterId promoterId) {
        return jpa.findByIdAndPromoterId(id.value(), promoterId.value()).map(mapper::toDomain);
    }

    @Override
    public PageResult<RiderAlert> findUnread(PromoterId promoterId, PageQuery page) {
        return Pages.toResult(jpa.findByPromoterIdAndReadFalse(promoterId.value(), Pages.toPageable(page, LAST_FIRST)), page, mapper::toDomain);
    }
}
