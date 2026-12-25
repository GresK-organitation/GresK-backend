package com.gresk.modules.agenda.infrastructure.persistence.adapter;

import com.gresk.modules.agenda.domain.model.AgendaEntry;
import com.gresk.modules.agenda.domain.model.AgendaEntryId;
import com.gresk.modules.agenda.domain.model.CalendarSyncAccountId;
import com.gresk.modules.agenda.domain.model.valueobject.AgendaPeriod;
import com.gresk.modules.agenda.domain.port.out.AgendaEntryRepository;
import com.gresk.modules.agenda.infrastructure.persistence.entity.AgendaEntryEntity;
import com.gresk.modules.agenda.infrastructure.persistence.mapper.AgendaEntryEntityMapper;
import com.gresk.modules.agenda.infrastructure.persistence.repository.AgendaEntryJpaRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AgendaEntryPersistenceAdapter implements AgendaEntryRepository {

    private final AgendaEntryJpaRepository jpa;
    private final AgendaEntryEntityMapper mapper;

    @Override
    @Transactional
    public AgendaEntry save(AgendaEntry entry) {
        AgendaEntryEntity changed = mapper.toEntity(entry);
        AgendaEntryEntity saved = jpa.findById(changed.getId()).orElseGet(() -> jpa.save(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<AgendaEntry> findById(AgendaEntryId id) {
        return jpa.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    public Optional<AgendaEntry> findByIdAndPromoter(AgendaEntryId id, PromoterId promoterId) {
        return jpa.findByIdAndPromoterId(id.value(), promoterId.value()).map(mapper::toDomain);
    }

    @Override
    public List<AgendaEntry> findAll(Collection<AgendaEntryId> ids) {
        return toDomain(jpa.findAllById(ids.stream().map(AgendaEntryId::value).toList()));
    }

    @Override
    public List<AgendaEntry> findSingle(PromoterId promoterId, AgendaPeriod period) {
        return toDomain(jpa.findSingle(promoterId.value(), period.from(), period.to()));
    }

    @Override
    public List<AgendaEntry> findSeries(PromoterId promoterId, AgendaPeriod period) {
        return toDomain(jpa.findSeries(promoterId.value(), period.from(), period.to()));
    }

    @Override
    public Map<AgendaEntryId, List<Instant>> findReplacedOccurrences(Collection<AgendaEntryId> seriesIds) {
        if (seriesIds.isEmpty()) return Map.of();
        return jpa.findReplacedOccurrences(seriesIds.stream().map(AgendaEntryId::value).toList()).stream().collect(Collectors.groupingBy(
                replaced -> new AgendaEntryId(replaced.getSeriesId()),
                Collectors.mapping(AgendaEntryJpaRepository.ReplacedOccurrence::getDate, Collectors.toList())));
    }

    @Override
    public List<AgendaEntry> findNotIn(CalendarSyncAccountId accountId, PromoterId promoterId, AgendaPeriod period, int limit) {
        return toDomain(jpa.findNotIn(accountId.value(), promoterId.value(), period.from(), period.to(), PageRequest.of(0, limit)));
    }

    @Override
    public List<AgendaEntry> findDueReminders(Instant now, Instant startedAfter, int limit) {
        return toDomain(jpa.findDueReminders(now, startedAfter, limit));
    }

    @Override
    @Transactional
    public void delete(AgendaEntryId id) {
        jpa.deleteById(id.value());
    }

    @Override
    @Transactional
    public void deleteReplacedOccurrences(AgendaEntryId seriesId, Instant from, Instant to) {
        jpa.deleteReplacedOccurrences(seriesId.value(), from, to);
    }

    private List<AgendaEntry> toDomain(List<AgendaEntryEntity> found) {
        return found.stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<AgendaEntry> findOpenTasks(UUID eventId, PromoterId promoterId, int limit) {
        return toDomain(jpa.findOpenTasks(eventId, promoterId.value(), Limit.of(limit)));
    }
}
