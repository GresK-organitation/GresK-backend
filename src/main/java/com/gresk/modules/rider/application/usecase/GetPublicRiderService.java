package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.rider.application.port.in.GetPublicRiderUseCase;
import com.gresk.modules.rider.domain.exception.RiderNotFoundException;
import com.gresk.modules.rider.domain.model.Rider;
import com.gresk.modules.rider.domain.port.out.RiderRepository;
import com.gresk.shared.domain.Secrets;
import com.gresk.shared.domain.id.RiderId;
import com.gresk.shared.domain.share.ShareLinks;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class GetPublicRiderService implements GetPublicRiderUseCase {

    private final RiderRepository riders;
    private final ShareLinks shareLinks;

    @Override
    public Rider execute(UUID riderId, String token) {
        return riders.findById(RiderId.of(riderId))
                .filter(rider -> Secrets.matches(rider.getShareToken(), token))
                .filter(shareLinks::visit)
                .orElseThrow(() -> new RiderNotFoundException(riderId));
    }
}
