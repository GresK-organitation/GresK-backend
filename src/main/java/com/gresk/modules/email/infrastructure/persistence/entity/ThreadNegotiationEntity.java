package com.gresk.modules.email.infrastructure.persistence.entity;

import com.gresk.modules.email.domain.model.valueobject.NegotiationChange;
import com.gresk.modules.email.domain.model.valueobject.NegotiationStatus;
import com.gresk.modules.email.domain.model.valueobject.NegotiationTerm;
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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "thread_negotiations")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ThreadNegotiationEntity {

    @Id
    private UUID id;

    @Version
    @Column(nullable = false)
    private Long version;

    @Column(name = "promoter_id", nullable = false, updatable = false)
    private UUID promoterId;

    @Column(name = "thread_id_external", nullable = false, updatable = false, length = 500)
    private String threadId;

    @Column(updatable = false, length = 500)
    private String subject;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String summary;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NegotiationStatus status;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private List<NegotiationTerm> terms;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private List<NegotiationChange> changes;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "open_points", nullable = false, columnDefinition = "jsonb")
    private List<String> openPoints;

    @Column(name = "message_count", nullable = false)
    private int messageCount;

    @Column(name = "last_email_id")
    private UUID lastEmailId;

    @Column(name = "last_email_at")
    private Instant lastEmailAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /** Copia lo que puede cambiar. */
    public void update(ThreadNegotiationEntity changed) {
        summary = changed.summary;
        status = changed.status;
        terms = changed.terms;
        changes = changed.changes;
        openPoints = changed.openPoints;
        messageCount = changed.messageCount;
        lastEmailId = changed.lastEmailId;
        lastEmailAt = changed.lastEmailAt;
        updatedAt = changed.updatedAt;
    }
}
