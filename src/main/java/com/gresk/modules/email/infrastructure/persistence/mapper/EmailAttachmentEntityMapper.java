package com.gresk.modules.email.infrastructure.persistence.mapper;

import com.gresk.modules.email.domain.model.EmailAttachment;
import com.gresk.modules.email.domain.model.EmailAttachmentId;
import com.gresk.modules.email.domain.model.EmailMessageId;
import com.gresk.modules.email.infrastructure.persistence.entity.EmailAttachmentEntity;
import com.gresk.shared.domain.id.PromoterId;
import org.springframework.stereotype.Component;

@Component
public class EmailAttachmentEntityMapper {

    public EmailAttachmentEntity toEntity(EmailAttachment source) {
        return EmailAttachmentEntity.builder()
                .id(source.getId().value())
                .emailId(source.getEmailId().value())
                .promoterId(source.getPromoterId().value())
                .partId(source.getPartId())
                .filename(source.getFilename())
                .mimeType(source.getMimeType())
                .sizeBytes(source.getSizeBytes())
                .sha256(source.getSha256())
                .storageKey(source.getStorageKey())
                .blockReason(source.getBlockReason())
                .kind(source.getKind())
                .reviewStatus(source.getReviewStatus())
                .reviewedAt(source.getReviewedAt())
                .createdAt(source.getCreatedAt())
                .build();
    }

    public EmailAttachment toDomain(EmailAttachmentEntity entity) {
        return EmailAttachment.reconstitute()
                .id(new EmailAttachmentId(entity.getId()))
                .emailId(new EmailMessageId(entity.getEmailId()))
                .promoterId(PromoterId.of(entity.getPromoterId()))
                .partId(entity.getPartId())
                .filename(entity.getFilename())
                .mimeType(entity.getMimeType())
                .sizeBytes(entity.getSizeBytes())
                .sha256(entity.getSha256())
                .storageKey(entity.getStorageKey())
                .blockReason(entity.getBlockReason())
                .kind(entity.getKind())
                .reviewStatus(entity.getReviewStatus())
                .reviewedAt(entity.getReviewedAt())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
