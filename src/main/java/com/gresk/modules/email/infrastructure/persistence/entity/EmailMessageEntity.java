package com.gresk.modules.email.infrastructure.persistence.entity;

import com.gresk.modules.email.domain.model.valueobject.EmailClassification;
import com.gresk.modules.email.domain.model.valueobject.EmailDirection;
import com.gresk.modules.email.domain.model.valueobject.ProcessingFailure;
import com.gresk.modules.email.domain.model.valueobject.ProcessingStatus;
import com.gresk.shared.domain.LinkStatus;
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

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "email_messages")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class EmailMessageEntity {

    @Id
    private UUID id;

    @Version
    @Column(nullable = false)
    private Long version;

    @Column(name = "promoter_id", nullable = false, updatable = false)
    private UUID promoterId;

    @Column(name = "event_id")
    private UUID eventId;

    @Column(name = "show_id")
    private UUID showId;

    @Enumerated(EnumType.STRING)
    @Column(name = "link_status", nullable = false, length = 12)
    private LinkStatus linkStatus;

    @Column(name = "message_id_external", nullable = false, updatable = false, length = 500)
    private String externalMessageId;

    @Column(name = "thread_id_external", updatable = false, length = 500)
    private String externalThreadId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false, length = 10)
    private EmailDirection direction;

    @Column(name = "from_address", nullable = false, updatable = false, length = 300)
    private String fromAddress;

    @Column(name = "from_name", updatable = false, length = 200)
    private String fromName;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "to_addresses", updatable = false, columnDefinition = "jsonb")
    private List<String> toAddresses;

    @Column(updatable = false, length = 500)
    private String subject;

    @Column(name = "body_text", updatable = false, columnDefinition = "TEXT")
    private String bodyText;

    @Column(name = "body_html", updatable = false, columnDefinition = "TEXT")
    private String bodyHtml;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "raw_headers", updatable = false, columnDefinition = "jsonb")
    private Map<String, String> headers;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "attachment_names", updatable = false, columnDefinition = "jsonb")
    private List<String> attachmentNames;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private EmailClassification classification;

    @Column(name = "classification_confidence", precision = 4, scale = 2)
    private BigDecimal classificationConfidence;

    @Enumerated(EnumType.STRING)
    @Column(name = "processing_status", nullable = false, length = 20)
    private ProcessingStatus processingStatus;

    @Column(name = "processing_attempts", nullable = false)
    private int processingAttempts;

    @Column(name = "last_attempt_at")
    private Instant lastAttemptAt;

    @Column(name = "next_attempt_at")
    private Instant nextAttemptAt;

    @Column(name = "processed_at")
    private Instant processedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "last_error", length = 30)
    private ProcessingFailure lastError;

    @Column(name = "received_at", nullable = false, updatable = false)
    private Instant receivedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /** Copia lo que puede cambiar. */
    public void update(EmailMessageEntity changed) {
        eventId = changed.eventId;
        showId = changed.showId;
        linkStatus = changed.linkStatus;
        classification = changed.classification;
        classificationConfidence = changed.classificationConfidence;
        processingStatus = changed.processingStatus;
        processingAttempts = changed.processingAttempts;
        lastAttemptAt = changed.lastAttemptAt;
        nextAttemptAt = changed.nextAttemptAt;
        processedAt = changed.processedAt;
        lastError = changed.lastError;
    }
}
