package com.gresk.modules.finance.infrastructure.persistence.adapter;

import com.gresk.modules.finance.domain.exception.EventFinancialPlanAlreadyExistsException;
import com.gresk.modules.finance.domain.model.EventFinancialPlan;
import com.gresk.modules.finance.domain.model.EventFinancialPlanId;
import com.gresk.modules.finance.domain.port.out.EventFinancialPlanRepository;
import com.gresk.modules.finance.infrastructure.persistence.entity.EventFinancialPlanEntity;
import com.gresk.modules.finance.infrastructure.persistence.mapper.EventFinancialPlanEntityMapper;
import com.gresk.modules.finance.infrastructure.persistence.repository.EventFinancialPlanJpaRepository;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventFinancialPlanPersistenceAdapter implements EventFinancialPlanRepository {

    private final EventFinancialPlanJpaRepository jpa;
    private final EventFinancialPlanEntityMapper mapper;

    @Override
    @Transactional
    public EventFinancialPlan save(EventFinancialPlan plan) {
        EventFinancialPlanEntity changed = mapper.toEntity(plan);
        EventFinancialPlanEntity saved = jpa.findById(changed.getId()).orElseGet(() -> insert(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<EventFinancialPlan> findByIdAndPromoterId(EventFinancialPlanId id, PromoterId promoterId) {
        return jpa.findByIdAndPromoterId(id.value(), promoterId.value()).map(mapper::toDomain);
    }

    @Override
    public Optional<EventFinancialPlan> findByEvent(EventId eventId, PromoterId promoterId) {
        return jpa.findByEventIdAndPromoterId(eventId.value(), promoterId.value()).map(mapper::toDomain);
    }

    /** Dos presupuestos a la vez del mismo concierto pasan los dos la comprobación previa: aquí decide la clave única. */
    private EventFinancialPlanEntity insert(EventFinancialPlanEntity created) {
        try {
            return jpa.saveAndFlush(created);
        } catch (DataIntegrityViolationException e) {
            throw new EventFinancialPlanAlreadyExistsException(created.getEventId());
        }
    }
}
