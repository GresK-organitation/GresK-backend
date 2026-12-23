package com.gresk.modules.passport.domain.port.out;

import com.gresk.modules.passport.domain.model.DigitalPassport;

import java.util.Optional;
import java.util.UUID;

/** El pasaporte de cada fan. */
public interface PassportRepository {

    Optional<DigitalPassport> findByUser(UUID userId);

    void save(DigitalPassport passport);
}
