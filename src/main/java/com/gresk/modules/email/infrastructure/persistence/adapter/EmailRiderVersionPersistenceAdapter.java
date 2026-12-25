package com.gresk.modules.email.infrastructure.persistence.adapter;

import com.gresk.modules.email.domain.model.EmailRiderVersion;
import com.gresk.modules.email.domain.model.EmailRiderVersionId;
import com.gresk.modules.email.domain.port.out.EmailRiderVersionRepository;
import com.gresk.modules.email.infrastructure.persistence.entity.EmailRiderVersionEntity;
import com.gresk.modules.email.infrastructure.persistence.mapper.EmailRiderVersionEntityMapper;
import com.gresk.modules.email.infrastructure.persistence.repository.EmailRiderVersionJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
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
public class EmailRiderVersionPersistenceAdapter implements EmailRiderVersionRepository {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "versionNumber");

    private final EmailRiderVersionJpaRepository jpa;
    private final EmailRiderVersionEntityMapper mapper;

    @Override
    @Transactional
    public EmailRiderVersion save(EmailRiderVersion version) {
        EmailRiderVersionEntity changed = mapper.toEntity(version);
        EmailRiderVersionEntity saved = jpa.findById(changed.getId()).orElseGet(() -> jpa.save(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<EmailRiderVersion> findById(EmailRiderVersionId id) {
        return jpa.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    public Optional<EmailRiderVersion> findLatest(UUID eventId) {
        return jpa.findFirstByEventIdOrderByVersionNumberDesc(eventId).map(mapper::toDomain);
    }

    @Override
    public Optional<EmailRiderVersion> findActive(UUID eventId) {
        return jpa.findFirstByEventIdAndConfirmedAtIsNotNullOrderByVersionNumberDesc(eventId).map(mapper::toDomain);
    }

    @Override
    public PageResult<EmailRiderVersion> findPage(UUID eventId, PageQuery page) {
        return Pages.toResult(jpa.findByEventId(eventId, Pages.toPageable(page, NEWEST_FIRST)), page, mapper::toDomain);
    }
}
