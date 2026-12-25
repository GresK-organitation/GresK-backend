package com.gresk.modules.email.infrastructure.persistence.mapper;

import com.gresk.modules.email.domain.model.ThreadNegotiation;
import com.gresk.modules.email.infrastructure.persistence.entity.ThreadNegotiationEntity;
import com.gresk.shared.domain.id.PromoterId;
import org.springframework.stereotype.Component;

@Component
public class ThreadNegotiationEntityMapper {

    public ThreadNegotiationEntity toEntity(ThreadNegotiation source) {
        return ThreadNegotiationEntity.builder()
                .id(source.getId())
                .promoterId(source.getPromoterId().value())
                .threadId(source.getThreadId())
                .subject(source.getSubject())
                .summary(source.getSummary())
                .status(source.getStatus())
                .terms(source.getTerms())
                .changes(source.getChanges())
                .openPoints(source.getOpenPoints())
                .messageCount(source.getMessageCount())
                .lastEmailId(source.getLastEmailId())
                .lastEmailAt(source.getLastEmailAt())
                .createdAt(source.getCreatedAt())
                .updatedAt(source.getUpdatedAt())
                .build();
    }

    public ThreadNegotiation toDomain(ThreadNegotiationEntity entity) {
        return ThreadNegotiation.reconstitute()
                .id(entity.getId())
                .promoterId(PromoterId.of(entity.getPromoterId()))
                .threadId(entity.getThreadId())
                .subject(entity.getSubject())
                .summary(entity.getSummary())
                .status(entity.getStatus())
                .terms(entity.getTerms())
                .changes(entity.getChanges())
                .openPoints(entity.getOpenPoints())
                .messageCount(entity.getMessageCount())
                .lastEmailId(entity.getLastEmailId())
                .lastEmailAt(entity.getLastEmailAt())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
