package com.gresk.modules.email.domain.model;

import com.gresk.modules.email.domain.model.valueobject.EmailProcessingResult;
import com.gresk.modules.email.domain.model.valueobject.ExtractedEntityType;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;

/** Un dato que la IA ha encontrado en un correo: un importe, una fecha, algo del rider… */
@Getter
public final class EmailEntityRecord {

    private final EmailEntityRecordId id;
    private final EmailMessageId emailId;
    private final ExtractedEntityType entityType;
    private final String entityKey;
    private final String entityValue;
    private final BigDecimal confidence;
    private final String sourceSnippet;
    private final boolean requiresAction;
    private final Instant actionedAt;
    private final Instant createdAt;

    @Builder(builderMethodName = "reconstitute", builderClassName = "Reconstitution")
    private EmailEntityRecord(EmailEntityRecordId id, EmailMessageId emailId, ExtractedEntityType entityType, String entityKey, String entityValue,
                              BigDecimal confidence, String sourceSnippet, boolean requiresAction, Instant actionedAt, Instant createdAt) {
        this.id = id;
        this.emailId = emailId;
        this.entityType = entityType;
        this.entityKey = entityKey;
        this.entityValue = entityValue;
        this.confidence = confidence;
        this.sourceSnippet = sourceSnippet;
        this.requiresAction = requiresAction;
        this.actionedAt = actionedAt;
        this.createdAt = createdAt;
    }

    public static EmailEntityRecord foundIn(EmailMessageId emailId, EmailProcessingResult.ExtractedEntity found) {
        return reconstitute().id(EmailEntityRecordId.generate()).emailId(emailId).entityType(found.type()).entityKey(found.key())
                .entityValue(found.value()).confidence(BigDecimal.valueOf(found.confidence()).setScale(2, RoundingMode.HALF_UP))
                .sourceSnippet(found.sourceSnippet()).requiresAction(found.requiresAction()).createdAt(Instant.now()).build();
    }

    public boolean isPending() {
        return requiresAction && actionedAt == null;
    }
}
