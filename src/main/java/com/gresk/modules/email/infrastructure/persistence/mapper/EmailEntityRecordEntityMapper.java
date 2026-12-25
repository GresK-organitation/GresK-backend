package com.gresk.modules.email.infrastructure.persistence.mapper;

import com.gresk.modules.email.domain.model.EmailEntityRecord;
import com.gresk.modules.email.domain.model.EmailEntityRecordId;
import com.gresk.modules.email.domain.model.EmailMessageId;
import com.gresk.modules.email.infrastructure.persistence.entity.EmailEntityRecordEntity;
import org.springframework.stereotype.Component;

@Component
public class EmailEntityRecordEntityMapper {

    public EmailEntityRecordEntity toEntity(EmailEntityRecord source) {
        return EmailEntityRecordEntity.builder()
                .id(source.getId().value())
                .emailId(source.getEmailId().value())
                .entityType(source.getEntityType())
                .entityKey(source.getEntityKey())
                .entityValue(source.getEntityValue())
                .confidence(source.getConfidence())
                .sourceSnippet(source.getSourceSnippet())
                .requiresAction(source.isRequiresAction())
                .actionedAt(source.getActionedAt())
                .createdAt(source.getCreatedAt())
                .build();
    }

    public EmailEntityRecord toDomain(EmailEntityRecordEntity entity) {
        return EmailEntityRecord.reconstitute()
                .id(new EmailEntityRecordId(entity.getId()))
                .emailId(new EmailMessageId(entity.getEmailId()))
                .entityType(entity.getEntityType())
                .entityKey(entity.getEntityKey())
                .entityValue(entity.getEntityValue())
                .confidence(entity.getConfidence())
                .sourceSnippet(entity.getSourceSnippet())
                .requiresAction(entity.isRequiresAction())
                .actionedAt(entity.getActionedAt())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
