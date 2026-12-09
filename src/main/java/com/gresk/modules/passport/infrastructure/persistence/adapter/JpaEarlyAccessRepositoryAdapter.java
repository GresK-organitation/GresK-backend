package com.gresk.modules.passport.infrastructure.persistence.adapter;

import com.gresk.modules.passport.domain.model.EarlyAccessConfig;
import com.gresk.modules.passport.domain.model.EarlyAccessRedemption;
import com.gresk.modules.passport.domain.port.out.EarlyAccessConfigRepositoryPort;
import com.gresk.modules.passport.domain.port.out.EarlyAccessRedemptionRepositoryPort;
import com.gresk.modules.passport.infrastructure.persistence.mapper.EarlyAccessMapper;
import com.gresk.modules.passport.infrastructure.persistence.repository.EarlyAccessConfigJpaRepository;
import com.gresk.modules.passport.infrastructure.persistence.repository.EarlyAccessRedemptionJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JpaEarlyAccessRepositoryAdapter implements EarlyAccessConfigRepositoryPort, EarlyAccessRedemptionRepositoryPort {

    private final EarlyAccessConfigJpaRepository configRepo;
    private final EarlyAccessRedemptionJpaRepository redemptionRepo;
    private final EarlyAccessMapper mapper;

    @Override
    public Optional<EarlyAccessConfig> findByEventId(UUID eventId) {
        return configRepo.findById(eventId).map(mapper::toDomain);
    }

    @Override
    @Transactional
    public void save(EarlyAccessConfig config) {
        configRepo.save(mapper.toEntity(config));
    }

    @Override
    public boolean existsByUserIdAndEventId(UUID userId, UUID eventId) {
        return redemptionRepo.existsByUserIdAndEventId(userId, eventId);
    }

    @Override
    public long countByEventId(UUID eventId) {
        return redemptionRepo.countByEventId(eventId);
    }

    @Override
    @Transactional
    public void save(EarlyAccessRedemption redemption) {
        redemptionRepo.save(mapper.toEntity(redemption));
    }
}
