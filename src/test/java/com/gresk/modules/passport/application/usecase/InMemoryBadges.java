package com.gresk.modules.passport.application.usecase;

import com.gresk.modules.passport.domain.model.CulturalBadge;
import com.gresk.modules.passport.domain.port.out.BadgeRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Las insignias, en memoria. */
class InMemoryBadges implements BadgeRepository {

    private final List<CulturalBadge> badges = new ArrayList<>();

    @Override
    public void saveIfAbsent(CulturalBadge badge) {
        if (findByUser(badge.userId()).stream().noneMatch(owned -> owned.type() == badge.type())) badges.add(badge);
    }

    @Override
    public List<CulturalBadge> findByUser(UUID userId) {
        return badges.stream().filter(badge -> badge.userId().equals(userId)).toList();
    }
}
