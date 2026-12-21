package com.gresk.modules.rider.application.usecase;

import com.gresk.shared.domain.id.PromoterId;
import com.gresk.modules.rider.application.command.AddLineItemCommand;
import com.gresk.modules.rider.domain.exception.RiderNotFoundException;
import com.gresk.modules.rider.domain.exception.RiderNotOwnedException;
import com.gresk.shared.domain.id.RiderId;
import com.gresk.modules.rider.domain.model.RiderItemCategory;
import com.gresk.modules.rider.domain.model.TechnicalRider;
import com.gresk.modules.rider.domain.port.out.RiderRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UpdateLineItemUseCase {

    private final RiderRepositoryPort riderRepository;

    @Transactional
    public TechnicalRider execute(String lineItemId, AddLineItemCommand command) {
        TechnicalRider rider = riderRepository.findById(RiderId.of(command.riderId()))
                .orElseThrow(() -> new RiderNotFoundException(command.riderId()));
        if (!rider.getPromoterId().equals(PromoterId.of(command.promoterId()))) {
            throw new RiderNotOwnedException(command.riderId());
        }
        rider.updateLineItem(UUID.fromString(lineItemId), RiderItemCategory.valueOf(command.category()),
                command.description(), command.quantity(), command.required(), command.attributes(), command.notes());
        return riderRepository.save(rider);
    }
}
