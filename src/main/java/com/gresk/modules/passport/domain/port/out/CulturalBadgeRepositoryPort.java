package com.gresk.modules.passport.domain.port.out;

import com.gresk.modules.passport.domain.model.CulturalBadge;
import com.gresk.modules.passport.domain.model.valueobject.BadgeType;

import java.util.List;
import java.util.UUID;

public interface CulturalBadgeRepositoryPort {
    boolean existsByUserIdAndType(UUID userId, BadgeType type);
    void save(CulturalBadge badge);
    List<CulturalBadge> findByUserId(UUID userId);
}
