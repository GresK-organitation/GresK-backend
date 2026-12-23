package com.gresk.modules.rider.infrastructure.persistence.adapter;

import com.gresk.modules.rider.domain.exception.ChecklistAlreadyExistsException;
import com.gresk.modules.rider.domain.model.EventRiderChecklist;
import com.gresk.modules.rider.domain.port.out.ChecklistRepository;
import com.gresk.modules.rider.infrastructure.persistence.entity.ChecklistEntity;
import com.gresk.modules.rider.infrastructure.persistence.mapper.ChecklistEntityMapper;
import com.gresk.modules.rider.infrastructure.persistence.repository.ChecklistJpaRepository;
import com.gresk.shared.domain.id.EventId;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ChecklistPersistenceAdapter implements ChecklistRepository {

    private final ChecklistJpaRepository jpa;
    private final ChecklistEntityMapper mapper;

    @Override
    @Transactional
    public EventRiderChecklist save(EventRiderChecklist checklist) {
        ChecklistEntity changed = mapper.toEntity(checklist);
        ChecklistEntity saved = jpa.findById(changed.getId()).orElseGet(() -> insert(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<EventRiderChecklist> findByEvent(EventId eventId) {
        return jpa.findByEventId(eventId.value()).map(mapper::toDomain);
    }

    @Override
    public List<EventRiderChecklist> findByEvents(Collection<UUID> eventIds) {
        return jpa.findByEventIdIn(eventIds).stream().map(mapper::toDomain).toList();
    }

    /** Dos peticiones a la vez para el mismo evento pasan las dos la comprobación previa: aquí decide la clave única. */
    private ChecklistEntity insert(ChecklistEntity checklist) {
        try {
            return jpa.saveAndFlush(checklist);
        } catch (DataIntegrityViolationException e) {
            throw new ChecklistAlreadyExistsException(checklist.getEventId());
        }
    }
}
