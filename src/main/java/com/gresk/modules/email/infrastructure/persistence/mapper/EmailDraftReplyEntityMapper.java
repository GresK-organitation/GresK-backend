package com.gresk.modules.email.infrastructure.persistence.mapper;

import com.gresk.modules.email.domain.model.EmailDraftReply;
import com.gresk.modules.email.domain.model.EmailDraftReplyId;
import com.gresk.modules.email.domain.model.EmailMessageId;
import com.gresk.modules.email.infrastructure.persistence.entity.EmailDraftReplyEntity;
import com.gresk.shared.domain.id.PromoterId;
import org.springframework.stereotype.Component;

@Component
public class EmailDraftReplyEntityMapper {

    public EmailDraftReplyEntity toEntity(EmailDraftReply source) {
        return EmailDraftReplyEntity.builder()
                .id(source.getId().value())
                .emailId(source.getEmailId().value())
                .promoterId(source.getPromoterId().value())
                .draftType(source.getDraftType())
                .subject(source.getSubject())
                .body(source.getBody())
                .editedBody(source.getEditedBody())
                .status(source.getStatus())
                .approvedAt(source.getApprovedAt())
                .sentAt(source.getSentAt())
                .createdAt(source.getCreatedAt())
                .build();
    }

    public EmailDraftReply toDomain(EmailDraftReplyEntity entity) {
        return EmailDraftReply.reconstitute()
                .id(new EmailDraftReplyId(entity.getId()))
                .emailId(new EmailMessageId(entity.getEmailId()))
                .promoterId(PromoterId.of(entity.getPromoterId()))
                .draftType(entity.getDraftType())
                .subject(entity.getSubject())
                .body(entity.getBody())
                .editedBody(entity.getEditedBody())
                .status(entity.getStatus())
                .approvedAt(entity.getApprovedAt())
                .sentAt(entity.getSentAt())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
