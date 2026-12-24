package com.gresk.modules.email.infrastructure.persistence.adapter;

import com.gresk.modules.email.domain.model.EmailAttachment;
import com.gresk.modules.email.domain.model.EmailAttachmentId;
import com.gresk.modules.email.domain.model.EmailMessageId;
import com.gresk.modules.email.domain.model.valueobject.ShowDocument;
import com.gresk.modules.email.domain.port.out.EmailAttachmentRepository;
import com.gresk.modules.email.infrastructure.persistence.entity.EmailAttachmentEntity;
import com.gresk.modules.email.infrastructure.persistence.mapper.EmailAttachmentEntityMapper;
import com.gresk.modules.email.infrastructure.persistence.repository.EmailAttachmentJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.infrastructure.persistence.Pages;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmailAttachmentPersistenceAdapter implements EmailAttachmentRepository {

    private final EmailAttachmentJpaRepository jpa;
    private final EmailAttachmentEntityMapper mapper;

    @Override
    @Transactional
    public EmailAttachment save(EmailAttachment attachment) {
        EmailAttachmentEntity changed = mapper.toEntity(attachment);
        EmailAttachmentEntity saved = jpa.findById(changed.getId()).orElseGet(() -> jpa.save(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<EmailAttachment> findById(EmailAttachmentId id) {
        return jpa.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    public List<EmailAttachment> findByEmail(EmailMessageId emailId) {
        return jpa.findByEmailIdOrderByCreatedAtAsc(emailId.value()).stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean exists(EmailMessageId emailId, String partId, String sha256) {
        return jpa.exists(emailId.value(), partId, sha256);
    }

    @Override
    public Optional<String> findNameInShow(EmailAttachmentId id, UUID showId, PromoterId promoterId) {
        return jpa.findNameInShow(id.value(), showId, promoterId.value());
    }

    @Override
    public PageResult<ShowDocument> findPageByShow(UUID showId, PromoterId promoterId, PageQuery page) {
        return Pages.toResult(jpa.findByShow(showId, promoterId.value(), Pages.toPageable(page)), page,
                row -> new ShowDocument(mapper.toDomain(row.getAttachment()), row.getSubject(), row.getSender()));
    }
}
