package com.gresk.modules.journal.infrastructure.persistence.adapter;

import com.gresk.modules.journal.domain.model.JournalEntry;
import com.gresk.modules.journal.domain.port.out.JournalEntryFilter;
import com.gresk.modules.journal.domain.port.out.JournalEntryRepository;
import com.gresk.modules.journal.infrastructure.persistence.entity.JournalEntryEntity;
import com.gresk.modules.journal.infrastructure.persistence.mapper.JournalEntryEntityMapper;
import com.gresk.modules.journal.infrastructure.persistence.repository.JournalEntryJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.JournalEntryId;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.infrastructure.persistence.Pages;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JournalEntryPersistenceAdapter implements JournalEntryRepository {

    private static final Sort LATEST_CONCERT_FIRST = Sort.by("approxDate", "createdAt", "id").descending();

    private final JournalEntryJpaRepository jpa;
    private final JournalEntryEntityMapper mapper;

    @Override
    @Transactional
    public JournalEntry save(JournalEntry entry) {
        JournalEntryEntity changed = mapper.toEntity(entry);
        JournalEntryEntity saved = jpa.findById(changed.getId()).orElse(changed);
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(jpa.save(saved));
    }

    @Override
    public Optional<JournalEntry> findById(JournalEntryId id) {
        return jpa.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    public List<JournalEntry> findAllById(Collection<JournalEntryId> ids) {
        return toDomain(jpa.findAllById(ids.stream().map(JournalEntryId::value).toList()));
    }

    @Override
    public PageResult<JournalEntry> find(JournalEntryFilter filter, PageQuery page) {
        return Pages.toResult(jpa.findAll(matching(filter), Pages.toPageable(page, LATEST_CONCERT_FIRST)), page, mapper::toDomain);
    }

    @Override
    public List<JournalEntry> findRecentPublicWithMedia(Collection<UserId> authors, Instant since, UserId viewer, int limit) {
        return toDomain(jpa.findRecentWithMedia(ids(authors), since, viewer.value(), Limit.of(limit)));
    }

    @Override
    public List<JournalEntry> findEventMedia(EventId eventId, Collection<UserId> authors, UserId viewer, int limit) {
        return toDomain(jpa.findEventMedia(eventId.value(), ids(authors), viewer.value(), Limit.of(limit)));
    }

    @Override
    @Transactional
    public void delete(JournalEntryId id) {
        jpa.deleteById(id.value());
    }

    private static Specification<JournalEntryEntity> matching(JournalEntryFilter filter) {
        Specification<JournalEntryEntity> matching = (entry, query, cb) -> cb.equal(entry.get("userId"), filter.userId().value());
        if (filter.artistId() != null) {
            matching = matching.and((entry, query, cb) -> cb.equal(entry.get("artistId"), filter.artistId().value()));
        }
        if (filter.genre() != null) matching = matching.and((entry, query, cb) -> cb.equal(entry.get("genre"), filter.genre()));
        if (filter.from() != null) {
            matching = matching.and((entry, query, cb) -> cb.greaterThanOrEqualTo(entry.get("approxDate"), filter.from()));
        }
        if (filter.to() != null) matching = matching.and((entry, query, cb) -> cb.lessThanOrEqualTo(entry.get("approxDate"), filter.to()));
        return matching;
    }

    private static List<UUID> ids(Collection<UserId> users) {
        return users.stream().map(UserId::value).toList();
    }

    private List<JournalEntry> toDomain(List<JournalEntryEntity> entries) {
        return entries.stream().map(mapper::toDomain).toList();
    }
}
