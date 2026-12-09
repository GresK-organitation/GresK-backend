package com.gresk.modules.passport.domain.port.out;

import com.gresk.modules.passport.domain.model.EarlyAccessRedemption;

import java.util.UUID;

public interface EarlyAccessRedemptionRepositoryPort {
    boolean existsByUserIdAndEventId(UUID userId, UUID eventId);
    long countByEventId(UUID eventId);
    void save(EarlyAccessRedemption redemption);
}
