package com.gresk.modules.email.infrastructure.persistence.mapper;

import com.gresk.modules.email.domain.model.EmailMessageId;
import com.gresk.modules.email.domain.model.EmailRiderVersion;
import com.gresk.modules.email.domain.model.EmailRiderVersionId;
import com.gresk.modules.email.infrastructure.persistence.entity.EmailRiderVersionEntity;
import org.springframework.stereotype.Component;

@Component
public class EmailRiderVersionEntityMapper {

    public EmailRiderVersionEntity toEntity(EmailRiderVersion source) {
        return EmailRiderVersionEntity.builder()
                .id(source.getId().value())
                .eventId(source.getEventId())
                .versionNumber(source.getVersionNumber())
                .sourceEmailId(source.getSourceEmailId() == null ? null : source.getSourceEmailId().value())
                .riderData(source.getRiderData())
                .diffFromPrevious(source.getDiffFromPrevious())
                .createdBy(source.getCreatedBy())
                .notes(source.getNotes())
                .createdAt(source.getCreatedAt())
                .confirmedAt(source.getConfirmedAt())
                .build();
    }

    public EmailRiderVersion toDomain(EmailRiderVersionEntity entity) {
        return EmailRiderVersion.reconstitute()
                .id(new EmailRiderVersionId(entity.getId()))
                .eventId(entity.getEventId())
                .versionNumber(entity.getVersionNumber())
                .sourceEmailId(entity.getSourceEmailId() == null ? null : new EmailMessageId(entity.getSourceEmailId()))
                .riderData(entity.getRiderData())
                .diffFromPrevious(entity.getDiffFromPrevious())
                .createdBy(entity.getCreatedBy())
                .notes(entity.getNotes())
                .createdAt(entity.getCreatedAt())
                .confirmedAt(entity.getConfirmedAt())
                .build();
    }
}
