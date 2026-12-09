package com.gresk.modules.passport.domain.port.out;

import com.gresk.modules.passport.domain.model.DigitalPassport;

import java.util.Optional;
import java.util.UUID;

public interface PassportRepositoryPort {
    Optional<DigitalPassport> findByUserId(UUID userId);
    void save(DigitalPassport passport);
}
