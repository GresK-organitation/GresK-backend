package com.gresk.modules.email.infrastructure.persistence.entity;

import com.gresk.modules.email.domain.model.valueobject.GmailStatus;
import com.gresk.modules.email.domain.model.valueobject.GmailSyncFailure;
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

/** Los tokens llegan aquí ya cifrados. */
@Entity
@Table(name = "promoter_gmail_tokens")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class GmailAccountEntity {

    @Id
    @Column(name = "promoter_id")
    private UUID promoterId;

    @Version
    @Column(nullable = false)
    private Long version;

    @Column(name = "gmail_address", length = 300)
    private String gmailAddress;

    @Column(name = "access_token", nullable = false, columnDefinition = "TEXT")
    private String accessToken;

    @Column(name = "refresh_token", nullable = false, columnDefinition = "TEXT")
    private String refreshToken;

    @Column(name = "token_expiry")
    private Instant tokenExpiry;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private GmailStatus status;

    @Column(name = "last_history_id")
    private Long lastHistoryId;

    @Column(name = "notified_history_id")
    private Long notifiedHistoryId;

    @Column(name = "watch_expiry")
    private Instant watchExpiresAt;

    @Column(name = "last_synced_at")
    private Instant lastSyncedAt;

    @Column(name = "syncing_until")
    private Instant syncingUntil;

    @Enumerated(EnumType.STRING)
    @Column(name = "last_error", length = 30)
    private GmailSyncFailure lastError;

    @Column(name = "label_id", length = 100)
    private String labelId;

    @Column(name = "label_name", length = 300)
    private String labelName;

    @Column(name = "connected_at", nullable = false)
    private Instant connectedAt;

    /** Copia lo que puede cambiar. */
    public void update(GmailAccountEntity changed) {
        gmailAddress = changed.gmailAddress;
        accessToken = changed.accessToken;
        refreshToken = changed.refreshToken;
        tokenExpiry = changed.tokenExpiry;
        status = changed.status;
        lastHistoryId = changed.lastHistoryId;
        notifiedHistoryId = changed.notifiedHistoryId;
        watchExpiresAt = changed.watchExpiresAt;
        lastSyncedAt = changed.lastSyncedAt;
        syncingUntil = changed.syncingUntil;
        lastError = changed.lastError;
        labelId = changed.labelId;
        labelName = changed.labelName;
        connectedAt = changed.connectedAt;
    }
}
