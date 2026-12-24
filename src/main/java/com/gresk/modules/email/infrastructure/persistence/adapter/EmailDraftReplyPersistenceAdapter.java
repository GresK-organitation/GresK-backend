package com.gresk.modules.email.infrastructure.persistence.adapter;

import com.gresk.modules.email.domain.model.EmailDraftReply;
import com.gresk.modules.email.domain.model.EmailDraftReplyId;
import com.gresk.modules.email.domain.model.valueobject.DraftReplyStatus;
import com.gresk.modules.email.domain.port.out.EmailDraftReplyRepository;
import com.gresk.modules.email.infrastructure.persistence.entity.EmailDraftReplyEntity;
import com.gresk.modules.email.infrastructure.persistence.mapper.EmailDraftReplyEntityMapper;
import com.gresk.modules.email.infrastructure.persistence.repository.EmailDraftReplyJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.infrastructure.persistence.Pages;
import lombok.RequiredArgsConstructor;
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
public class EmailDraftReplyPersistenceAdapter implements EmailDraftReplyRepository {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"));

    private final EmailDraftReplyJpaRepository jpa;
    private final EmailDraftReplyEntityMapper mapper;

    @Override
    @Transactional
    public EmailDraftReply save(EmailDraftReply draft) {
        EmailDraftReplyEntity changed = mapper.toEntity(draft);
        EmailDraftReplyEntity saved = jpa.findById(changed.getId()).orElseGet(() -> jpa.save(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<EmailDraftReply> findById(EmailDraftReplyId id) {
        return jpa.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    @Transactional
    public Optional<EmailDraftReply> findByIdForUpdate(EmailDraftReplyId id) {
        return jpa.findByIdForUpdate(id.value()).map(mapper::toDomain);
    }

    @Override
    public PageResult<EmailDraftReply> findPendingPage(PromoterId promoterId, PageQuery page) {
        return Pages.toResult(jpa.findByPromoterIdAndStatus(promoterId.value(), DraftReplyStatus.PENDING_REVIEW, Pages.toPageable(page, NEWEST_FIRST)),
                page, mapper::toDomain);
    }

    @Override
    public int countPendingByEvent(UUID eventId, PromoterId promoterId) {
        return jpa.countByEvent(eventId, promoterId.value(), DraftReplyStatus.PENDING_REVIEW);
    }

    @Override
    public List<EmailDraftReplyId> findApprovedBefore(Instant limit) {
        return jpa.findIdsApprovedBefore(DraftReplyStatus.APPROVED, limit).stream().map(EmailDraftReplyId::new).toList();
    }
}
