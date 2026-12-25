package com.gresk.modules.agenda.infrastructure.persistence.entity;

import com.gresk.modules.agenda.domain.model.valueobject.CalendarProvider;
import com.gresk.modules.agenda.domain.model.valueobject.SyncStatus;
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
@Table(name = "calendar_sync_accounts")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CalendarSyncAccountEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "promoter_id", updatable = false, nullable = false) private UUID promoterId;

    @Enumerated(EnumType.STRING)
    @Column(updatable = false, nullable = false, length = 20)
    private CalendarProvider provider;

    @Column(name = "external_account_email", length = 300) private String externalAccountEmail;
    @Column(name = "client_state_secret", nullable = false) private String clientStateSecret;
    @Column(name = "access_token_ciphertext", columnDefinition = "TEXT") private String accessTokenCiphertext;
    @Column(name = "refresh_token_ciphertext", columnDefinition = "TEXT") private String refreshTokenCiphertext;
    @Column(name = "token_expiry") private Instant tokenExpiry;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SyncStatus status;

    @Column(name = "sync_token", columnDefinition = "TEXT") private String syncToken;
    @Column(name = "last_synced_at") private Instant lastSyncedAt;
    @Column(name = "syncing_until") private Instant syncingUntil;
    @Column(name = "last_error", columnDefinition = "TEXT") private String lastError;

    // Cada proveedor tiene sus columnas para el mismo dato
    @Column(name = "watch_channel_id") private String watchChannelId;
    @Column(name = "watch_resource_id") private String watchResourceId;
    @Column(name = "watch_expiry") private Instant watchExpiry;
    @Column(name = "ms_subscription_id") private String msSubscriptionId;
    @Column(name = "ms_subscription_expiry") private Instant msSubscriptionExpiry;

    @Version
    private Long version;

    @Column(name = "created_at", updatable = false, nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    public void update(CalendarSyncAccountEntity changed) {
        externalAccountEmail = changed.externalAccountEmail;
        clientStateSecret = changed.clientStateSecret;
        accessTokenCiphertext = changed.accessTokenCiphertext;
        refreshTokenCiphertext = changed.refreshTokenCiphertext;
        tokenExpiry = changed.tokenExpiry;
        status = changed.status;
        syncToken = changed.syncToken;
        lastSyncedAt = changed.lastSyncedAt;
        syncingUntil = changed.syncingUntil;
        lastError = changed.lastError;
        watchChannelId = changed.watchChannelId;
        watchResourceId = changed.watchResourceId;
        watchExpiry = changed.watchExpiry;
        msSubscriptionId = changed.msSubscriptionId;
        msSubscriptionExpiry = changed.msSubscriptionExpiry;
        updatedAt = changed.updatedAt;
    }
}
