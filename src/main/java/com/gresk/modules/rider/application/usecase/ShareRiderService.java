package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.rider.application.port.in.ShareRiderUseCase;
import com.gresk.modules.rider.domain.model.Rider;
import com.gresk.shared.domain.share.ShareLink;
import com.gresk.shared.domain.share.ShareLinks;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ShareRiderService implements ShareRiderUseCase {

    private final OwnedRiders ownedRiders;
    private final ShareLinks shareLinks;

    @Override
    @Transactional(readOnly = true)
    public ShareLink find(UUID riderId, UUID promoterId) {
        return shareLinks.find(ownedRiders.find(riderId, promoterId));
    }

    @Override
    public Rider open(UUID riderId, UUID promoterId, Integer days) {
        return ownedRiders.change(riderId, promoterId, rider -> shareLinks.open(rider, days));
    }

    @Override
    public void revoke(UUID riderId, UUID promoterId) {
        ownedRiders.change(riderId, promoterId, shareLinks::revoke);
    }
}
