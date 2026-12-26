package com.gresk.modules.passport.application.usecase;

import com.gresk.modules.passport.domain.model.EarlyAccessConfig;
import com.gresk.modules.passport.domain.port.out.EarlyAccessRepository;
import com.gresk.modules.ticket.api.EarlyAccessProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/** Mientras el acceso anticipado está activo solo compra quien lo ha canjeado. Al desactivarlo se abre la venta a todos. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EarlyAccessService implements EarlyAccessProvider {

    private final EarlyAccessRepository earlyAccess;

    @Override
    public boolean canBuy(UUID userId, UUID eventId) {
        return !earlyAccess.findConfig(eventId).map(EarlyAccessConfig::enabled).orElse(false) || earlyAccess.hasRedeemed(userId, eventId);
    }
}
