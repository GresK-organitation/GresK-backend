package com.gresk.modules.passport.infrastructure.persistence.mapper;

import com.gresk.modules.passport.domain.model.EarlyAccessConfig;
import com.gresk.modules.passport.domain.model.EarlyAccessRedemption;
import com.gresk.modules.passport.domain.model.valueobject.LoyaltyLevel;
import com.gresk.modules.passport.infrastructure.persistence.entity.EarlyAccessConfigEntity;
import com.gresk.modules.passport.infrastructure.persistence.entity.EarlyAccessRedemptionEntity;
import org.springframework.stereotype.Component;

@Component
public class EarlyAccessMapper {

    public EarlyAccessConfig toDomain(EarlyAccessConfigEntity e) {
        return EarlyAccessConfig.reconstitute(e.getEventId(), e.isEnabled(), LoyaltyLevel.valueOf(e.getMinLevel()), e.getQuota());
    }

    public EarlyAccessConfigEntity toEntity(EarlyAccessConfig config) {
        return EarlyAccessConfigEntity.builder()
                .eventId(config.getEventId())
                .enabled(config.isEnabled())
                .minLevel(config.getMinLevel().name())
                .quota(config.getQuota())
                .build();
    }

    public EarlyAccessRedemption toDomain(EarlyAccessRedemptionEntity e) {
        return EarlyAccessRedemption.reconstitute(e.getId(), e.getUserId(), e.getEventId(), e.getRedeemedAt());
    }

    public EarlyAccessRedemptionEntity toEntity(EarlyAccessRedemption redemption) {
        return EarlyAccessRedemptionEntity.builder()
                .id(redemption.getId())
                .userId(redemption.getUserId())
                .eventId(redemption.getEventId())
                .redeemedAt(redemption.getRedeemedAt())
                .build();
    }
}
