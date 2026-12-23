package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.rider.application.port.in.AddLineItemUseCase;
import com.gresk.modules.rider.domain.model.Rider;
import com.gresk.modules.rider.domain.model.RiderLineItem;
import com.gresk.modules.rider.domain.model.valueobject.LineItemRequest;
import com.gresk.modules.rider.domain.port.out.RiderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AddLineItemService implements AddLineItemUseCase {

    private final OwnedRiders ownedRiders;
    private final RiderRepository riders;

    @Override
    public RiderLineItem execute(UUID riderId, UUID promoterId, LineItemRequest item) {
        Rider rider = ownedRiders.find(riderId, promoterId);
        RiderLineItem added = rider.addLineItem(item);
        riders.save(rider);
        return added;
    }
}
