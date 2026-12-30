package com.gresk.modules.promoter.application.usecase;

import com.gresk.modules.account.api.AccountApi;
import com.gresk.modules.promoter.domain.exception.PromoterNotActiveException;
import com.gresk.modules.promoter.domain.exception.PromoterNotFoundException;
import com.gresk.modules.promoter.domain.model.Promoter;
import com.gresk.modules.promoter.domain.port.out.PromoterRepository;
import com.gresk.shared.domain.AccountStatus;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Carga promotoras y comprueba que su cuenta esté activa. */
@Component
@RequiredArgsConstructor
class ActivePromoters {

    private final PromoterRepository promoters;
    private final AccountApi accounts;

    void requireActive(UUID promoterId) {
        if (accounts.statusOf(promoterId) != AccountStatus.ACTIVE) throw new PromoterNotActiveException(promoterId);
    }

    Promoter get(UUID promoterId) {
        requireActive(promoterId);
        PromoterId id = PromoterId.of(promoterId);
        return promoters.findById(id).orElseThrow(() -> new PromoterNotFoundException(id));
    }
}
