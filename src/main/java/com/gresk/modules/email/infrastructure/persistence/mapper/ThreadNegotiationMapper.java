package com.gresk.modules.email.infrastructure.persistence.mapper;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gresk.modules.email.domain.model.NegotiationChange;
import com.gresk.modules.email.domain.model.NegotiationTerm;
import com.gresk.modules.email.domain.model.ThreadNegotiation;
import com.gresk.modules.email.infrastructure.persistence.entity.ThreadNegotiationEntity;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ThreadNegotiationMapper {

    private final ObjectMapper objectMapper;

    public ThreadNegotiation toDomain(ThreadNegotiationEntity e) {
        return ThreadNegotiation.reconstitute(
                e.getId(), PromoterId.of(e.getPromoterId()), e.getThreadIdExternal(), e.getSubject(),
                e.getSummary(), e.getStatus(),
                read(e.getTerms(), new TypeReference<List<NegotiationTerm>>() {}),
                read(e.getChanges(), new TypeReference<List<NegotiationChange>>() {}),
                read(e.getOpenPoints(), new TypeReference<List<String>>() {}),
                e.getMessageCount(), e.getLastEmailId(), e.getLastEmailAt(), e.getCreatedAt(), e.getUpdatedAt());
    }

    public ThreadNegotiationEntity toEntity(ThreadNegotiation n) {
        return ThreadNegotiationEntity.builder()
                .id(n.getId())
                .promoterId(n.getPromoterId().value())
                .threadIdExternal(n.getThreadId())
                .subject(n.getSubject())
                .summary(n.getSummary())
                .status(n.getStatus())
                .terms(write(n.getTerms()))
                .changes(write(n.getChanges()))
                .openPoints(write(n.getOpenPoints()))
                .messageCount(n.getMessageCount())
                .lastEmailId(n.getLastEmailId())
                .lastEmailAt(n.getLastEmailAt())
                .createdAt(n.getCreatedAt())
                .updatedAt(n.getUpdatedAt())
                .build();
    }

    private <T> List<T> read(String json, TypeReference<List<T>> type) {
        if (json == null || json.isBlank()) return List.of();
        try {
            return objectMapper.readValue(json, type);
        } catch (Exception e) {
            return List.of();
        }
    }

    private String write(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            return "[]";
        }
    }
}
