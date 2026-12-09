package com.gresk.modules.passport.infrastructure.persistence.adapter;

import com.gresk.modules.passport.domain.model.CulturalBadge;
import com.gresk.modules.passport.domain.model.valueobject.BadgeType;
import com.gresk.modules.passport.domain.port.out.CulturalBadgeRepositoryPort;
import com.gresk.modules.passport.infrastructure.persistence.mapper.CulturalBadgeMapper;
import com.gresk.modules.passport.infrastructure.persistence.repository.CulturalBadgeJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JpaCulturalBadgeRepositoryAdapter implements CulturalBadgeRepositoryPort {

    private final CulturalBadgeJpaRepository repo;
    private final CulturalBadgeMapper mapper;

    @Override
    public boolean existsByUserIdAndType(UUID userId, BadgeType type) {
        return repo.existsByUserIdAndBadgeType(userId, type.name());
    }

    @Override
    @Transactional
    public void save(CulturalBadge badge) {
        repo.save(mapper.toEntity(badge));
    }

    @Override
    public List<CulturalBadge> findByUserId(UUID userId) {
        return repo.findByUserIdOrderByEarnedAtDesc(userId).stream().map(mapper::toDomain).toList();
    }
}
