package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.rider.application.port.in.PublishRiderUseCase;
import com.gresk.modules.rider.domain.model.Rider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class PublishRiderService implements PublishRiderUseCase {

    private final OwnedRiders ownedRiders;

    @Override
    public Rider execute(UUID riderId, UUID promoterId) {
        return ownedRiders.change(riderId, promoterId, Rider::publish);
    }
}
