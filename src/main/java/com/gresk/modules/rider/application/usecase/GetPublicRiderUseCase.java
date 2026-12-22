package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.rider.domain.exception.RiderNotFoundException;
import com.gresk.modules.rider.domain.model.TechnicalRider;
import com.gresk.modules.rider.domain.port.out.RiderRepositoryPort;
import com.gresk.shared.domain.Secrets;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetPublicRiderUseCase {

    private final RiderRepositoryPort riderRepository;

    @Transactional(readOnly = true)
    public TechnicalRider execute(String riderId, String shareToken) {
        TechnicalRider rider = riderRepository.findById(
                        com.gresk.shared.domain.id.RiderId.of(riderId))
                .orElseThrow(() -> new RiderNotFoundException(riderId));

        if (!Secrets.matches(rider.getShareToken(), shareToken)) {
            throw new RiderNotFoundException(riderId);
        }

        return rider;
    }
}
