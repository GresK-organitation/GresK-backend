package com.gresk.modules.email.infrastructure.persistence.adapter;

import com.gresk.modules.email.domain.model.EmailAttachment;
import com.gresk.modules.email.domain.model.EmailAttachmentId;
import com.gresk.modules.email.domain.model.EmailMessageId;
import com.gresk.modules.email.domain.port.out.EmailAttachmentRepository;
import com.gresk.modules.email.infrastructure.persistence.mapper.EmailAttachmentEntityMapper;
import com.gresk.modules.email.infrastructure.persistence.repository.EmailAttachmentJpaRepository;
import com.gresk.shared.domain.id.PromoterId;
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

    private final EmailAttachmentJpaRepository repo;
    private final EmailAttachmentEntityMapper        mapper;

    @Override
    @Transactional
    public EmailAttachment save(EmailAttachment attachment) {
        return mapper.toDomain(repo.save(mapper.toEntity(attachment)));
    }

    @Override
    public Optional<EmailAttachment> findById(EmailAttachmentId id) {
        return repo.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    public List<EmailAttachment> findByEmailId(EmailMessageId emailId) {
        return repo.findByEmailIdOrderByCreatedAtAsc(emailId.value()).stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean existsByEmailIdAndPartId(EmailMessageId emailId, String partId) {
        return repo.existsByEmailIdAndPartId(emailId.value(), partId);
    }

    @Override
    public boolean existsByEmailIdAndSha256(EmailMessageId emailId, String sha256) {
        return repo.existsByEmailIdAndSha256(emailId.value(), sha256);
    }

    @Override
    public List<EmailAttachment> findByShowId(UUID showId, PromoterId promoterId) {
        return repo.findByShow(showId, promoterId.value()).stream().map(mapper::toDomain).toList();
    }
}
