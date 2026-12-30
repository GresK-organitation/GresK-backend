package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.rider.application.port.in.UpdateLineItemUseCase;
import com.gresk.modules.rider.domain.model.Rider;
import com.gresk.modules.rider.domain.model.valueobject.LineItemRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdateLineItemService implements UpdateLineItemUseCase {

    private final OwnedRiders ownedRiders;

    @Override
    public Rider execute(UUID riderId, UUID promoterId, UUID itemId, LineItemRequest item) {
        return ownedRiders.change(riderId, promoterId, rider -> rider.updateLineItem(itemId, item));
    }
}
