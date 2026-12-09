package com.gresk.modules.email.infrastructure.persistence.mapper;

import com.gresk.modules.email.domain.model.EmailAttachment;
import com.gresk.modules.email.domain.model.EmailAttachmentId;
import com.gresk.modules.email.domain.model.EmailMessageId;
import com.gresk.modules.email.infrastructure.persistence.entity.EmailAttachmentEntity;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import org.springframework.stereotype.Component;

@Component
public class EmailAttachmentMapper {

    public EmailAttachment toDomain(EmailAttachmentEntity e) {
        return EmailAttachment.reconstitute(
                EmailAttachmentId.of(e.getId()), EmailMessageId.of(e.getEmailId()), PromoterId.of(e.getPromoterId()),
                e.getPartId(), e.getFilename(), e.getMimeType(), e.getSizeBytes(), e.getSha256(),
                e.getStorageKey(), e.getKind(), e.getReviewStatus(), e.getReviewedAt(), e.getBlockReason(), e.getCreatedAt());
    }

    public EmailAttachmentEntity toEntity(EmailAttachment a) {
        return EmailAttachmentEntity.builder()
                .id(a.getId().value())
                .emailId(a.getEmailId().value())
                .promoterId(a.getPromoterId().value())
                .partId(a.getPartId())
                .filename(a.getFilename())
                .mimeType(a.getMimeType())
                .sizeBytes(a.getSizeBytes())
                .sha256(a.getSha256())
                .storageKey(a.getStorageKey())
                .kind(a.getKind())
                .reviewStatus(a.getReviewStatus())
                .reviewedAt(a.getReviewedAt())
                .blockReason(a.getBlockReason())
                .createdAt(a.getCreatedAt())
                .build();
    }
}
