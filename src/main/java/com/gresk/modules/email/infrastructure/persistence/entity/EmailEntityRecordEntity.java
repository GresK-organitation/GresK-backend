package com.gresk.modules.email.infrastructure.persistence.entity;

import com.gresk.modules.email.domain.model.valueobject.ExtractedEntityType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "email_entities")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class EmailEntityRecordEntity {

    @Id
    private UUID id;

    @Version
    @Column(nullable = false)
    private Long version;

    @Column(name = "email_id", nullable = false, updatable = false)
    private UUID emailId;

    @Enumerated(EnumType.STRING)
    @Column(name = "entity_type", nullable = false, updatable = false, length = 50)
    private ExtractedEntityType entityType;

    @Column(name = "entity_key", updatable = false, length = 200)
    private String entityKey;

    @Column(name = "entity_value", nullable = false, updatable = false, columnDefinition = "TEXT")
    private String entityValue;

    @Column(updatable = false, precision = 4, scale = 2)
    private BigDecimal confidence;

    @Column(name = "source_snippet", updatable = false, columnDefinition = "TEXT")
    private String sourceSnippet;

    @Column(name = "requires_action", nullable = false, updatable = false)
    private boolean requiresAction;

    @Column(name = "actioned_at", updatable = false)
    private Instant actionedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
