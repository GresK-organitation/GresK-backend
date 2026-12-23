package com.gresk.modules.agenda.infrastructure.persistence.adapter;

import com.gresk.modules.agenda.domain.model.AgendaEntryId;
import com.gresk.modules.agenda.domain.model.CalendarEventMapping;
import com.gresk.modules.agenda.domain.model.CalendarSyncAccountId;
import com.gresk.modules.agenda.domain.port.out.CalendarEventMappingRepository;
import com.gresk.modules.agenda.infrastructure.persistence.entity.CalendarEventMappingEntity;
import com.gresk.modules.agenda.infrastructure.persistence.repository.CalendarEventMappingJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional
public class CalendarEventMappingPersistenceAdapter implements CalendarEventMappingRepository {

    private final CalendarEventMappingJpaRepository jpa;

    @Override
    public void save(CalendarEventMapping mapping) {
        jpa.findByAccountIdAndLocalEntryId(mapping.accountId().value(), mapping.entryId().value())
                .ifPresentOrElse(found -> found.update(mapping), () -> jpa.save(toEntity(mapping)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CalendarEventMapping> findByExternalIds(CalendarSyncAccountId accountId, Collection<String> externalEventIds) {
        return jpa.findByAccountIdAndExternalEventIdIn(accountId.value(), externalEventIds).stream()
                .map(CalendarEventMappingPersistenceAdapter::toDomain).toList();
    }

    @Override
    public void delete(CalendarEventMapping mapping) {
        jpa.deleteByEntry(mapping.accountId().value(), mapping.entryId().value());
    }

    @Override
    public void deleteByAccount(CalendarSyncAccountId accountId) {
        jpa.deleteByAccount(accountId.value());
    }

    private static CalendarEventMappingEntity toEntity(CalendarEventMapping mapping) {
        return CalendarEventMappingEntity.builder().id(UUID.randomUUID()).accountId(mapping.accountId().value())
                .localEntryId(mapping.entryId().value()).localType(CalendarEventMappingEntity.AGENDA_ENTRY)
                .externalEventId(mapping.externalEventId()).externalVersion(mapping.externalVersion())
                .lastPushedAt(mapping.lastPushedAt()).lastPulledAt(mapping.lastPulledAt()).build();
    }

    private static CalendarEventMapping toDomain(CalendarEventMappingEntity entity) {
        return new CalendarEventMapping(new CalendarSyncAccountId(entity.getAccountId()), new AgendaEntryId(entity.getLocalEntryId()),
                entity.getExternalEventId(), entity.getExternalVersion(), entity.getLastPushedAt(), entity.getLastPulledAt());
    }
}
