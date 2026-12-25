package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.rider.api.FulfillmentSource;
import com.gresk.modules.rider.application.port.in.SetLineItemFulfillmentUseCase;
import com.gresk.modules.rider.domain.model.Rider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class SetLineItemFulfillmentService implements SetLineItemFulfillmentUseCase {

    private final OwnedRiders ownedRiders;

    @Override
    public Rider execute(UUID riderId, UUID promoterId, UUID itemId, FulfillmentSource source) {
        return ownedRiders.change(riderId, promoterId, rider -> rider.setFulfillment(itemId, source));
    }
}
