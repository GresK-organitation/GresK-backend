package com.gresk.modules.rider.application.usecase;

import com.gresk.shared.infrastructure.share.ShareLinks;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.modules.rider.domain.exception.RiderNotFoundException;
import com.gresk.modules.rider.domain.exception.RiderNotOwnedException;
import com.gresk.modules.rider.domain.model.RiderId;
import com.gresk.modules.rider.domain.model.TechnicalRider;
import com.gresk.modules.rider.domain.port.out.RiderRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("riderGenerateShareLinkUseCase")
@RequiredArgsConstructor
public class GenerateShareLinkUseCase {

    private final RiderRepositoryPort riderRepository;
    private final ShareLinks shareLinks;

    @Transactional
    public String execute(String riderId, String promoterId, Integer days) {
        return open(owned(riderId, promoterId), days);
    }

    /** @param days validez; null = no cambiar la de un enlace que ya funciona (30 si es nuevo) */
    @Transactional
    public String open(TechnicalRider rider, Integer days) {
        // Un enlace caducado no revive: se sustituye por otro.
        if (rider.getShareToken() != null && shareLinks.isExpired(rider.getShareToken())) {
            shareLinks.forget(rider.getShareToken());
            rider.revokeShareToken();
        }
        boolean fresh = rider.getShareToken() == null;
        String token = rider.generateShareToken();
        riderRepository.save(rider);
        if (days != null || fresh) shareLinks.expireIn(token, days != null ? days : ShareLinks.DEFAULT_DAYS);
        return token;
    }

    @Transactional
    public void revoke(String riderId, String promoterId) {
        TechnicalRider rider = owned(riderId, promoterId);
        shareLinks.forget(rider.getShareToken());
        rider.revokeShareToken();
        riderRepository.save(rider);
    }

    @Transactional(readOnly = true)
    public ShareLinks.Info info(String riderId, String promoterId) {
        return shareLinks.info(owned(riderId, promoterId).getShareToken());
    }

    private TechnicalRider owned(String riderId, String promoterId) {
        TechnicalRider rider = riderRepository.findById(RiderId.of(riderId))
                .orElseThrow(() -> new RiderNotFoundException(riderId));
        if (!rider.getPromoterId().equals(PromoterId.of(promoterId))) {
            throw new RiderNotOwnedException(riderId);
        }
        return rider;
    }
}
