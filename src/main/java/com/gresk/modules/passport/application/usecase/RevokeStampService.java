package com.gresk.modules.passport.application.usecase;

import com.gresk.modules.passport.domain.exception.PassportNotFoundException;
import com.gresk.modules.passport.domain.exception.StampNotFoundException;
import com.gresk.modules.passport.domain.model.DigitalPassport;
import com.gresk.modules.passport.domain.model.Stamp;
import com.gresk.modules.passport.domain.model.valueobject.LoyaltyLevel;
import com.gresk.modules.passport.domain.model.valueobject.RevocationReason;
import com.gresk.modules.passport.domain.port.out.PassportRepositoryPort;
import com.gresk.modules.passport.domain.port.out.StampRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * MVP: revocación manual (disputas de fraude), sin integración automática con reembolsos —
 * el módulo de tickets todavía no tiene flujo de cancelación/reembolso que disparar aquí.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class RevokeStampService {

    private final StampRepositoryPort stampRepository;
    private final PassportRepositoryPort passportRepository;

    public void handle(UUID stampId, String reasonCode, String detail) {
        Stamp stamp = stampRepository.findById(stampId)
                .orElseThrow(() -> new StampNotFoundException("Sello no encontrado: " + stampId));

        stamp.revoke(RevocationReason.of(reasonCode, detail));
        stampRepository.save(stamp);

        DigitalPassport passport = passportRepository.findByUserId(stamp.getUserId())
                .orElseThrow(() -> new PassportNotFoundException("Pasaporte no encontrado para usuario: " + stamp.getUserId()));
        long activeCount = stampRepository.countActiveByUserId(stamp.getUserId());
        passport.applyLevel(LoyaltyLevel.resolveFor(activeCount));
        passportRepository.save(passport);
    }
}
