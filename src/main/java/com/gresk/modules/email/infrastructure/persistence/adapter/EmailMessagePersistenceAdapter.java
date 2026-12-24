package com.gresk.modules.email.infrastructure.persistence.adapter;

import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.EmailMessageId;
import com.gresk.modules.email.domain.model.valueobject.EmailClassification;
import com.gresk.modules.email.domain.model.valueobject.EmailLink;
import com.gresk.modules.email.domain.model.valueobject.EventEmailStats;
import com.gresk.modules.email.domain.port.out.EmailMessageRepository;
import com.gresk.modules.email.infrastructure.persistence.entity.EmailMessageEntity;
import com.gresk.modules.email.infrastructure.persistence.mapper.EmailMessageEntityMapper;
import com.gresk.modules.email.infrastructure.persistence.repository.EmailMessageJpaRepository.ClassificationCount;
import com.gresk.modules.email.infrastructure.persistence.repository.EmailMessageJpaRepository;
import com.gresk.shared.domain.LinkStatus;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.infrastructure.persistence.Pages;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmailMessagePersistenceAdapter implements EmailMessageRepository {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Order.desc("receivedAt"), Sort.Order.desc("id"));
    private static final Sort OLDEST_FIRST = Sort.by(Sort.Order.asc("receivedAt"), Sort.Order.asc("id"));

    private final EmailMessageJpaRepository jpa;
    private final EmailMessageEntityMapper mapper;

    @Override
    @Transactional
    public EmailMessage save(EmailMessage email) {
        EmailMessageEntity changed = mapper.toEntity(email);
        EmailMessageEntity saved = jpa.findById(changed.getId()).orElseGet(() -> jpa.save(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<EmailMessage> findById(EmailMessageId id) {
        return jpa.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    @Transactional
    public Optional<EmailMessage> findByIdForUpdate(EmailMessageId id) {
        return jpa.findByIdForUpdate(id.value()).map(mapper::toDomain);
    }

    @Override
    public Optional<EmailMessage> findByExternalId(PromoterId promoterId, String externalMessageId) {
        return jpa.findByPromoterIdAndExternalMessageId(promoterId.value(), externalMessageId).map(mapper::toDomain);
    }

    @Override
    public PageResult<EmailMessage> findPage(PromoterId promoterId, PageQuery page) {
        return Pages.toResult(jpa.findByPromoterId(promoterId.value(), Pages.toPageable(page, NEWEST_FIRST)), page, mapper::toDomain);
    }

    @Override
    public PageResult<EmailMessage> findPageByEvent(UUID eventId, PromoterId promoterId, PageQuery page) {
        return Pages.toResult(jpa.findByEventIdAndPromoterId(eventId, promoterId.value(), Pages.toPageable(page, NEWEST_FIRST)), page, mapper::toDomain);
    }

    @Override
    public PageResult<EmailMessage> findThreadPage(PromoterId promoterId, String threadId, PageQuery page) {
        return Pages.toResult(jpa.findByPromoterIdAndExternalThreadId(promoterId.value(), threadId, Pages.toPageable(page, OLDEST_FIRST)),
                page, mapper::toDomain);
    }

    @Override
    public List<EmailMessage> findLatestInThread(PromoterId promoterId, String threadId, int limit) {
        return jpa.findByPromoterIdAndExternalThreadId(promoterId.value(), threadId, PageRequest.of(0, limit, NEWEST_FIRST)).getContent()
                .reversed().stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<EmailLink> findThreadLink(PromoterId promoterId, String threadId, Set<LinkStatus> statuses) {
        return jpa.findLinkedInThread(promoterId.value(), threadId, statuses, PageRequest.of(0, 1, NEWEST_FIRST)).stream().findFirst()
                .map(mapper::toDomain).map(EmailMessage::getLink);
    }

    @Override
    @Transactional
    public void relinkThread(EmailMessage source, EmailLink previous) {
        EmailLink link = source.getLink();
        jpa.relinkThread(source.getPromoterId().value(), source.getExternalThreadId(), source.getId().value(), link.status(), link.showId(),
                link.eventId(), previous.status(), previous.showId(), previous.eventId());
    }

    @Override
    public EventEmailStats countByEvent(UUID eventId, PromoterId promoterId) {
        List<ClassificationCount> rows = jpa.countByClassification(eventId, promoterId.value());
        Map<EmailClassification, Integer> byClassification = new EnumMap<>(EmailClassification.class);
        rows.stream().filter(row -> row.getClassification() != null)
                .forEach(row -> byClassification.put(row.getClassification(), (int) row.getTotal()));
        return new EventEmailStats((int) rows.stream().mapToLong(ClassificationCount::getTotal).sum(),
                rows.stream().map(ClassificationCount::getLastReceivedAt).max(Comparator.naturalOrder()).orElse(null), byClassification);
    }

    @Override
    public List<EmailMessageId> findToProcess(Instant now, Instant stuckBefore, int limit) {
        return jpa.findToProcess(now, stuckBefore, PageRequest.of(0, limit)).stream().map(EmailMessageId::new).toList();
    }
}
