package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.rider.domain.exception.RiderNotFoundException;
import com.gresk.modules.rider.domain.model.Rider;
import com.gresk.modules.rider.domain.port.out.RiderRepository;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.RiderId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.function.Consumer;

/** Busca y cambia los riders de una promotora. */
@Component
@RequiredArgsConstructor
class OwnedRiders {

    private final RiderRepository riders;

    /** Si es de otra promotora, como si no existiera. */
    Rider find(UUID riderId, UUID promoterId) {
        return riders.findByIdAndPromoter(RiderId.of(riderId), PromoterId.of(promoterId)).orElseThrow(() -> new RiderNotFoundException(riderId));
    }

    Rider change(UUID riderId, UUID promoterId, Consumer<Rider> change) {
        Rider rider = find(riderId, promoterId);
        change.accept(rider);
        return riders.save(rider);
    }
}
