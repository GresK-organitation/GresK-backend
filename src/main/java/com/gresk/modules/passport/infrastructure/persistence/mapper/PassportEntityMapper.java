package com.gresk.modules.passport.infrastructure.persistence.mapper;

import com.gresk.modules.passport.domain.model.CulturalBadge;
import com.gresk.modules.passport.domain.model.DigitalPassport;
import com.gresk.modules.passport.domain.model.EarlyAccessConfig;
import com.gresk.modules.passport.domain.model.RevocationReason;
import com.gresk.modules.passport.domain.model.Stamp;
import com.gresk.modules.passport.domain.model.StampArtwork;
import com.gresk.modules.passport.infrastructure.persistence.entity.CulturalBadgeEntity;
import com.gresk.modules.passport.infrastructure.persistence.entity.DigitalPassportEntity;
import com.gresk.modules.passport.infrastructure.persistence.entity.EarlyAccessConfigEntity;
import com.gresk.modules.passport.infrastructure.persistence.entity.PassportStampEntity;
import org.springframework.stereotype.Component;

@Component
public class PassportEntityMapper {

    public DigitalPassport toDomain(DigitalPassportEntity entity) {
        return DigitalPassport.reconstitute(entity.getUserId(), entity.getCurrentLevel(), entity.getCreatedAt());
    }

    public DigitalPassportEntity toEntity(DigitalPassport passport) {
        return DigitalPassportEntity.builder().userId(passport.getUserId()).currentLevel(passport.getCurrentLevel())
                .createdAt(passport.getCreatedAt()).build();
    }

    public Stamp toDomain(PassportStampEntity entity) {
        return Stamp.reconstitute(entity.getId(), entity.getUserId(), entity.getTicketId(), entity.getEventId(), entity.getVenueId(),
                entity.getVenueCapacity(), new StampArtwork(entity.getPosterAssetId(), entity.getEventTitle(), entity.getVenueName(),
                        entity.getVenueCity(), entity.getEventDate()), entity.getIssuedAt(), entity.getStatus(),
                entity.getRevocationCode() == null ? null : new RevocationReason(entity.getRevocationCode(), entity.getRevocationDetail()));
    }

    public CulturalBadge toDomain(CulturalBadgeEntity entity) {
        return new CulturalBadge(entity.getId(), entity.getUserId(), entity.getBadgeType(), entity.getEarnedAt(), entity.getCriteria());
    }

    public EarlyAccessConfig toDomain(EarlyAccessConfigEntity entity) {
        return new EarlyAccessConfig(entity.getEventId(), entity.isEnabled(), entity.getMinLevel(), entity.getQuota());
    }

    public EarlyAccessConfigEntity toEntity(EarlyAccessConfig config) {
        return EarlyAccessConfigEntity.builder().eventId(config.eventId()).enabled(config.enabled()).minLevel(config.minLevel())
                .quota(config.quota()).build();
    }
}
