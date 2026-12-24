package com.gresk.modules.email.infrastructure.persistence.mapper;

import com.gresk.modules.email.domain.model.GmailAccount;
import com.gresk.modules.email.infrastructure.persistence.entity.GmailAccountEntity;
import com.gresk.shared.domain.id.PromoterId;
import org.springframework.stereotype.Component;

@Component
public class GmailAccountEntityMapper {

    public GmailAccount toDomain(GmailAccountEntity e) {
        return GmailAccount.reconstitute(
                PromoterId.of(e.getPromoterId()),
                e.getAccessToken(),
                e.getRefreshToken(),
                e.getTokenExpiry(),
                e.getGmailAddress(),
                e.getWatchExpiry(),
                e.getLastHistoryId(),
                e.getConnectedAt()
        );
    }

    public GmailAccountEntity toEntity(GmailAccount t) {
        return GmailAccountEntity.builder()
                .promoterId(t.getPromoterId().value())
                .accessToken(t.getAccessToken())
                .refreshToken(t.getRefreshToken())
                .tokenExpiry(t.getTokenExpiry())
                .gmailAddress(t.getGmailAddress())
                .watchExpiry(t.getWatchExpiry())
                .lastHistoryId(t.getLastHistoryId())
                .connectedAt(t.getConnectedAt())
                .build();
    }
}
