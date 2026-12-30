package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.rider.application.port.in.GetRiderUseCase;
import com.gresk.modules.rider.domain.model.Rider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetRiderService implements GetRiderUseCase {

    private final OwnedRiders ownedRiders;

    @Override
    public Rider execute(UUID riderId, UUID promoterId) {
        return ownedRiders.find(riderId, promoterId);
    }
}
