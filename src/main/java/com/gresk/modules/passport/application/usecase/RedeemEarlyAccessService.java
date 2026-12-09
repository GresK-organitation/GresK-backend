package com.gresk.modules.passport.application.usecase;

import com.gresk.modules.passport.application.command.RedeemEarlyAccessCommand;
import com.gresk.modules.passport.domain.exception.EarlyAccessAlreadyRedeemedException;
import com.gresk.modules.passport.domain.exception.EarlyAccessNotConfiguredException;
import com.gresk.modules.passport.domain.exception.EarlyAccessNotEligibleException;
import com.gresk.modules.passport.domain.exception.EarlyAccessQuotaExceededException;
import com.gresk.modules.passport.domain.model.DigitalPassport;
import com.gresk.modules.passport.domain.model.EarlyAccessConfig;
import com.gresk.modules.passport.domain.model.EarlyAccessRedemption;
import com.gresk.modules.passport.domain.port.out.EarlyAccessConfigRepositoryPort;
import com.gresk.modules.passport.domain.port.out.EarlyAccessRedemptionRepositoryPort;
import com.gresk.modules.passport.domain.port.out.PassportRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * MVP: un único beneficio tangible (early access con cupo por evento). Descuentos de
 * guardarropa y pruebas de sonido quedan fuera hasta v1.1/v1.2 (requieren integración
 * operativa con el promotor) — ver auditoría de gamificación, sección MVP.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class RedeemEarlyAccessService {

    private final EarlyAccessConfigRepositoryPort configRepository;
    private final EarlyAccessRedemptionRepositoryPort redemptionRepository;
    private final PassportRepositoryPort passportRepository;

    public void handle(RedeemEarlyAccessCommand command) {
        EarlyAccessConfig config = configRepository.findByEventId(command.eventId())
                .orElseThrow(() -> new EarlyAccessNotConfiguredException(
                        "Este evento no tiene early access configurado"));

        DigitalPassport passport = passportRepository.findByUserId(command.userId())
                .orElseGet(() -> DigitalPassport.createFor(command.userId()));

        if (!config.isEligible(passport.getCurrentLevel())) {
            throw new EarlyAccessNotEligibleException(
                    "Nivel insuficiente o early access desactivado para este evento");
        }
        if (redemptionRepository.existsByUserIdAndEventId(command.userId(), command.eventId())) {
            throw new EarlyAccessAlreadyRedeemedException(
                    "Ya has canjeado el early access para este evento");
        }
        if (redemptionRepository.countByEventId(command.eventId()) >= config.getQuota()) {
            throw new EarlyAccessQuotaExceededException(
                    "Se ha agotado el cupo de early access para este evento");
        }

        redemptionRepository.save(EarlyAccessRedemption.create(command.userId(), command.eventId()));
    }
}
