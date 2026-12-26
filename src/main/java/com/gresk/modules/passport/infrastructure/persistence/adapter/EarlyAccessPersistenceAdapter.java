package com.gresk.modules.passport.infrastructure.persistence.adapter;

import com.gresk.modules.passport.domain.model.EarlyAccessConfig;
import com.gresk.modules.passport.domain.model.EarlyAccessRedemption;
import com.gresk.modules.passport.domain.port.out.EarlyAccessRepository;
import com.gresk.modules.passport.infrastructure.persistence.entity.EarlyAccessConfigEntity;
import com.gresk.modules.passport.infrastructure.persistence.mapper.PassportEntityMapper;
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
public class EarlyAccessPersistenceAdapter implements EarlyAccessRepository {

    private final EarlyAccessConfigJpaRepository configs;
    private final EarlyAccessRedemptionJpaRepository redemptions;
    private final PassportEntityMapper mapper;

    @Override
    @Transactional
    public void save(EarlyAccessConfig config) {
        EarlyAccessConfigEntity changed = mapper.toEntity(config);
        EarlyAccessConfigEntity saved = configs.findById(changed.getEventId()).orElse(changed);
        if (saved != changed) saved.update(changed);
        configs.save(saved);
    }

    @Override
    public Optional<EarlyAccessConfig> findConfig(UUID eventId) {
        return configs.findById(eventId).map(mapper::toDomain);
    }

    @Override
    @Transactional
    public Optional<EarlyAccessConfig> lockConfig(UUID eventId) {
        return configs.lockByEventId(eventId).map(mapper::toDomain);
    }

    @Override
    public boolean hasRedeemed(UUID userId, UUID eventId) {
        return redemptions.existsByUserIdAndEventId(userId, eventId);
    }

    @Override
    public long countRedemptions(UUID eventId) {
        return redemptions.countByEventId(eventId);
    }

    @Override
    @Transactional
    public boolean saveIfAbsent(EarlyAccessRedemption redemption) {
        return redemptions.insertIfMissing(redemption.id(), redemption.userId(), redemption.eventId(), redemption.redeemedAt()) > 0;
    }
}
