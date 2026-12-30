package com.gresk.modules.event.application.usecase;

import com.gresk.modules.event.application.command.CreateEventCommand;
import com.gresk.modules.event.application.dto.EventDetails;
import com.gresk.modules.event.application.port.in.CreateEventUseCase;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.FlashDeal;
import com.gresk.modules.event.domain.port.out.EventRepository;
import com.gresk.modules.promoter.api.PromoterApi;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.AssetId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionOperations;

@Service
@RequiredArgsConstructor
public class CreateEventService implements CreateEventUseCase {

    private final EventRepository events;
    private final PromoterApi promoters;
    private final EventSheets sheets;
    private final EventLineups lineups;
    private final TransactionOperations transaction;

    @Override
    public EventDetails execute(CreateEventCommand command) {
        promoters.requireActive(command.promoterId());
        return sheets.withCover(command.sheet().coverImage(), cover -> transaction.execute(status -> create(command, cover)));
    }

    private EventDetails create(CreateEventCommand command, AssetId cover) {
        Event event = Event.create(command.sheet().title(), PromoterId.of(command.promoterId()));
        sheets.apply(command.sheet(), cover, event);
        event.revealAt(command.revealAt());
        if (command.discount() != null) {
            event.scheduleDiscount(FlashDeal.ofPercent(command.discount().percent(), command.discount().hoursThreshold()));
        }
        return lineups.of(events.save(event));
    }
}
