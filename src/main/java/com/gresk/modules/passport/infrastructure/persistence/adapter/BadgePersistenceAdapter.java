package com.gresk.modules.passport.infrastructure.persistence.adapter;

import com.gresk.modules.passport.domain.model.CulturalBadge;
import com.gresk.modules.passport.domain.port.out.BadgeRepository;
import com.gresk.modules.passport.infrastructure.persistence.mapper.PassportEntityMapper;
import com.gresk.modules.passport.infrastructure.persistence.repository.CulturalBadgeJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BadgePersistenceAdapter implements BadgeRepository {

    private final CulturalBadgeJpaRepository jpa;
    private final PassportEntityMapper mapper;

    @Override
    @Transactional
    public void saveIfAbsent(CulturalBadge badge) {
        jpa.insertIfMissing(badge.id(), badge.userId(), badge.type().name(), badge.earnedAt(), badge.criteria());
    }

    @Override
    public List<CulturalBadge> findByUser(UUID userId) {
        return jpa.findByUserIdOrderByEarnedAtDesc(userId).stream().map(mapper::toDomain).toList();
    }
}
