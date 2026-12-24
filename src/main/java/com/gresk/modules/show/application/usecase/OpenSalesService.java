package com.gresk.modules.show.application.usecase;

import com.gresk.modules.event.api.EventListingApi;
import com.gresk.modules.show.application.port.in.OpenSalesUseCase;
import com.gresk.modules.show.domain.model.Show;
import io.micrometer.core.annotation.Timed;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class OpenSalesService implements OpenSalesUseCase {

    private final OwnedShows ownedShows;
    private final EventListingApi listings;

    @Override
    @Timed("gresk.usecase")
    public Show execute(UUID showId, UUID promoterId) {
        return ownedShows.changeStatus(showId, promoterId, show -> {
            show.openSales();
            listings.publish(show.getLinkedMarketplaceEventId(), promoterId);
        });
    }
}
