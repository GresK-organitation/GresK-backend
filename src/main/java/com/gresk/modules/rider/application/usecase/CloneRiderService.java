package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.rider.application.port.in.CloneRiderUseCase;
import com.gresk.modules.rider.domain.model.Rider;
import com.gresk.modules.rider.domain.port.out.RiderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CloneRiderService implements CloneRiderUseCase {

    private final OwnedRiders ownedRiders;
    private final RiderRepository riders;

    @Override
    public Rider execute(UUID riderId, UUID promoterId) {
        return riders.save(ownedRiders.find(riderId, promoterId).copy());
    }
}
