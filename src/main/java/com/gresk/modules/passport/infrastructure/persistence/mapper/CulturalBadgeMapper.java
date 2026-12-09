package com.gresk.modules.passport.infrastructure.persistence.mapper;

import com.gresk.modules.passport.domain.model.CulturalBadge;
import com.gresk.modules.passport.domain.model.valueobject.BadgeType;
import com.gresk.modules.passport.infrastructure.persistence.entity.CulturalBadgeEntity;
import org.springframework.stereotype.Component;

@Component
public class CulturalBadgeMapper {

    public CulturalBadge toDomain(CulturalBadgeEntity e) {
        return CulturalBadge.reconstitute(e.getId(), e.getUserId(), BadgeType.valueOf(e.getBadgeType()),
                e.getEarnedAt(), e.getCriteriaSnapshot());
    }

    public CulturalBadgeEntity toEntity(CulturalBadge badge) {
        return CulturalBadgeEntity.builder()
                .id(badge.getId())
                .userId(badge.getUserId())
                .badgeType(badge.getType().name())
                .earnedAt(badge.getEarnedAt())
                .criteriaSnapshot(badge.getCriteriaSnapshot())
                .build();
    }
}
