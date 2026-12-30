package com.gresk.modules.agenda.infrastructure.persistence.mapper;

import com.gresk.modules.agenda.domain.model.CalendarSyncAccount;
import com.gresk.modules.agenda.domain.model.CalendarSyncAccountId;
import com.gresk.modules.agenda.domain.model.valueobject.CalendarProvider;
import com.gresk.modules.agenda.domain.model.valueobject.OAuthTokenRef;
import com.gresk.modules.agenda.domain.model.valueobject.WatchChannel;
import com.gresk.modules.agenda.infrastructure.persistence.entity.CalendarSyncAccountEntity;
import com.gresk.shared.domain.id.PromoterId;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class CalendarSyncAccountEntityMapper {

    public CalendarSyncAccount toDomain(CalendarSyncAccountEntity entity) {
        return CalendarSyncAccount.reconstitute()
                .id(new CalendarSyncAccountId(entity.getId()))
                .promoterId(PromoterId.of(entity.getPromoterId()))
                .provider(entity.getProvider())
                .createdAt(entity.getCreatedAt())
                .externalAccountEmail(entity.getExternalAccountEmail())
                .clientStateSecret(entity.getClientStateSecret())
                .tokens(entity.getAccessTokenCiphertext() == null ? null
                        : new OAuthTokenRef(entity.getAccessTokenCiphertext(), entity.getRefreshTokenCiphertext(), entity.getTokenExpiry()))
                .status(entity.getStatus())
                .syncToken(entity.getSyncToken())
                .lastSyncedAt(entity.getLastSyncedAt())
                .syncingUntil(entity.getSyncingUntil())
                .lastError(entity.getLastError())
                .watchChannel(toChannel(entity))
                .build();
    }

    public CalendarSyncAccountEntity toEntity(CalendarSyncAccount account) {
        var entity = CalendarSyncAccountEntity.builder()
                .id(account.getId().value())
                .promoterId(account.getPromoterId().value())
                .provider(account.getProvider())
                .externalAccountEmail(account.getExternalAccountEmail())
                .clientStateSecret(account.getClientStateSecret())
                .status(account.getStatus())
                .syncToken(account.getSyncToken())
                .lastSyncedAt(account.getLastSyncedAt())
                .syncingUntil(account.getSyncingUntil())
                .lastError(account.getLastError())
                .createdAt(account.getCreatedAt())
                .updatedAt(Instant.now());
        OAuthTokenRef tokens = account.getTokens();
        if (tokens != null) {
            entity.accessTokenCiphertext(tokens.accessTokenCiphertext()).refreshTokenCiphertext(tokens.refreshTokenCiphertext())
                    .tokenExpiry(tokens.tokenExpiry());
        }
        WatchChannel channel = account.getWatchChannel();
        if (channel != null && account.getProvider() == CalendarProvider.GOOGLE) {
            entity.watchChannelId(channel.id()).watchResourceId(channel.resourceId()).watchExpiry(channel.expiresAt());
        } else if (channel != null) {
            entity.msSubscriptionId(channel.id()).msSubscriptionExpiry(channel.expiresAt());
        }
        return entity.build();
    }

    private static WatchChannel toChannel(CalendarSyncAccountEntity entity) {
        if (entity.getProvider() == CalendarProvider.GOOGLE) {
            return entity.getWatchChannelId() == null ? null
                    : new WatchChannel(entity.getWatchChannelId(), entity.getWatchResourceId(), entity.getWatchExpiry());
        }
        return entity.getMsSubscriptionId() == null ? null
                : new WatchChannel(entity.getMsSubscriptionId(), null, entity.getMsSubscriptionExpiry());
    }
}
