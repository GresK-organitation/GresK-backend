package com.gresk.modules.passport.application.usecase;

import com.gresk.modules.passport.application.port.in.RedeemEarlyAccessUseCase;
import com.gresk.modules.passport.domain.exception.EarlyAccessAlreadyRedeemedException;
import com.gresk.modules.passport.domain.exception.EarlyAccessNotConfiguredException;
import com.gresk.modules.passport.domain.exception.EarlyAccessNotEligibleException;
import com.gresk.modules.passport.domain.exception.EarlyAccessQuotaExceededException;
import com.gresk.modules.passport.domain.model.DigitalPassport;
import com.gresk.modules.passport.domain.model.EarlyAccessConfig;
import com.gresk.modules.passport.domain.model.EarlyAccessRedemption;
import com.gresk.modules.passport.domain.model.LoyaltyLevel;
import com.gresk.modules.passport.domain.port.out.EarlyAccessRepository;
import com.gresk.modules.passport.domain.port.out.PassportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class RedeemEarlyAccessService implements RedeemEarlyAccessUseCase {

    private final EarlyAccessRepository earlyAccess;
    private final PassportRepository passports;

    @Override
    public void execute(UUID userId, UUID eventId) {
        EarlyAccessConfig config = earlyAccess.findConfig(eventId).orElseThrow(EarlyAccessNotConfiguredException::new);
        LoyaltyLevel level = passports.findByUser(userId).map(DigitalPassport::getCurrentLevel).orElse(LoyaltyLevel.BRONZE);
        if (!config.admits(level)) throw new EarlyAccessNotEligibleException();
        if (earlyAccess.hasRedeemed(userId, eventId)) throw new EarlyAccessAlreadyRedeemedException();
        if (earlyAccess.countRedemptions(eventId) >= config.quota()) throw new EarlyAccessQuotaExceededException();
        if (!earlyAccess.saveIfAbsent(EarlyAccessRedemption.of(userId, eventId))) throw new EarlyAccessAlreadyRedeemedException();
    }
}
