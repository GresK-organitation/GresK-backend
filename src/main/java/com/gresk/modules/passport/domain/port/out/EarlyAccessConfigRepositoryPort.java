package com.gresk.modules.passport.domain.port.out;

import com.gresk.modules.passport.domain.model.EarlyAccessConfig;

import java.util.Optional;
import java.util.UUID;

public interface EarlyAccessConfigRepositoryPort {
    Optional<EarlyAccessConfig> findByEventId(UUID eventId);
    void save(EarlyAccessConfig config);
}
