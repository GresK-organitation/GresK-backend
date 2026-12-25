package com.gresk.modules.email.infrastructure.persistence.entity;

import com.gresk.modules.email.domain.model.valueobject.DraftReplyStatus;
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

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "email_draft_replies")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class EmailDraftReplyEntity {

    @Id
    private UUID id;

    @Version
    @Column(nullable = false)
    private Long version;

    @Column(name = "email_id", nullable = false, updatable = false)
    private UUID emailId;

    @Column(name = "promoter_id", nullable = false, updatable = false)
    private UUID promoterId;

    @Column(name = "draft_type", nullable = false, updatable = false, length = 50)
    private String draftType;

    @Column(updatable = false, length = 500)
    private String subject;

    @Column(nullable = false, updatable = false, columnDefinition = "TEXT")
    private String body;

    @Column(name = "edited_body", columnDefinition = "TEXT")
    private String editedBody;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private DraftReplyStatus status;

    @Column(name = "approved_at")
    private Instant approvedAt;

    @Column(name = "sent_at")
    private Instant sentAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /** Copia lo que puede cambiar. */
    public void update(EmailDraftReplyEntity changed) {
        editedBody = changed.editedBody;
        status = changed.status;
        approvedAt = changed.approvedAt;
        sentAt = changed.sentAt;
    }
}
