package com.gresk.modules.passport.application.usecase;

import com.gresk.modules.passport.domain.model.DigitalPassport;
import com.gresk.modules.passport.domain.port.out.PassportRepository;
import com.gresk.modules.passport.domain.port.out.StampRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Ajusta el nivel de un pasaporte a los sellos que tiene. */
@Component
@RequiredArgsConstructor
class PassportLevels {

    private final PassportRepository passports;
    private final StampRepository stamps;

    void refresh(UUID userId) {
        DigitalPassport passport = passports.findByUser(userId).orElseGet(() -> DigitalPassport.createFor(userId));
        passport.applyStamps(stamps.countActive(userId));
        passports.save(passport);
    }
}
