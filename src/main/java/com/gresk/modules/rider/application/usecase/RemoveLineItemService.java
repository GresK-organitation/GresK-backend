package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.rider.application.port.in.RemoveLineItemUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class RemoveLineItemService implements RemoveLineItemUseCase {

    private final OwnedRiders ownedRiders;

    @Override
    public void execute(UUID riderId, UUID promoterId, UUID itemId) {
        ownedRiders.change(riderId, promoterId, rider -> rider.removeLineItem(itemId));
    }
}
