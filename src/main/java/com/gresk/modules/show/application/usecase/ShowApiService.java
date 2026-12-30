package com.gresk.modules.show.application.usecase;

import com.gresk.modules.show.api.ShowApi;
import com.gresk.modules.show.api.ShowView;
import com.gresk.modules.show.application.command.SettleShowCommand;
import com.gresk.modules.show.application.port.in.SettleShowUseCase;
import com.gresk.modules.show.domain.model.Show;
import com.gresk.modules.show.domain.model.ShowId;
import com.gresk.modules.show.domain.port.out.ShowRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShowApiService implements ShowApi {

    private final ShowRepository shows;
    private final OwnedShows ownedShows;
    private final SettleShowUseCase settleShow;

    @Override
    public Optional<ShowView> find(UUID showId, UUID promoterId) {
        return shows.findByIdAndPromoter(new ShowId(showId), PromoterId.of(promoterId)).map(ShowApiService::toView);
    }

    @Override
    public ShowView get(UUID showId, UUID promoterId) {
        return toView(ownedShows.find(showId, promoterId));
    }

    @Override
    public Optional<ShowView> findByEvent(UUID eventId, UUID promoterId) {
        return shows.findByEventAndPromoter(eventId, PromoterId.of(promoterId)).map(ShowApiService::toView);
    }

    @Override
    @Transactional
    public void settle(UUID showId, UUID promoterId, int attendance, BigDecimal revenue, BigDecimal costs) {
        settleShow.execute(new SettleShowCommand(showId, promoterId, attendance, revenue, costs));
    }

    private static ShowView toView(Show show) {
        return new ShowView(show.getId().value(), show.getName(), show.getLinkedMarketplaceEventId());
    }
}
