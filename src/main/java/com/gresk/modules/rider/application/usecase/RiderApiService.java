package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.rider.api.ChecklistProgressView;
import com.gresk.modules.rider.api.RiderApi;
import com.gresk.modules.rider.api.RiderView;
import com.gresk.modules.rider.domain.model.Rider;
import com.gresk.modules.rider.domain.port.out.ChecklistRepository;
import com.gresk.modules.rider.domain.port.out.RiderRepository;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.RiderId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class RiderApiService implements RiderApi {

    private final RiderRepository riders;
    private final ChecklistRepository checklists;

    @Override
    public boolean isOwnedBy(UUID riderId, UUID promoterId) {
        return riders.findByIdAndPromoter(RiderId.of(riderId), PromoterId.of(promoterId)).isPresent();
    }

    @Override
    public Optional<RiderView> findLatestPublished(UUID artistId, UUID promoterId) {
        return riders.findLatestPublished(ArtistId.of(artistId), PromoterId.of(promoterId)).map(RiderApiService::toView);
    }

    @Override
    public Optional<ChecklistProgressView> findChecklistProgress(UUID eventId) {
        return checklists.findByEvent(new EventId(eventId))
                .map(checklist -> new ChecklistProgressView(checklist.requiredCount(), checklist.pendingCount()));
    }

    private static RiderView toView(Rider rider) {
        return new RiderView(rider.getId().value(), rider.getLineItems().stream().map(item -> new RiderView.Item(item.id(),
                item.request().category(), item.request().description(), item.request().quantity(), item.fulfillmentSource())).toList());
    }
}
