package com.gresk.modules.event.application.usecase;

import com.gresk.modules.event.application.command.UpdateEventCommand;
import com.gresk.modules.event.application.dto.EventDetails;
import com.gresk.modules.event.application.port.in.UpdateEventUseCase;
import com.gresk.modules.event.domain.exception.EventNotFoundException;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.port.out.EventRepository;
import com.gresk.modules.promoter.api.PromoterApi;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.AssetId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionOperations;

@Service
@RequiredArgsConstructor
public class UpdateEventService implements UpdateEventUseCase {

    private final EventRepository events;
    private final OwnedEvents ownedEvents;
    private final PromoterApi promoters;
    private final EventSheets sheets;
    private final EventLineups lineups;
    private final TransactionOperations transaction;

    @Override
    public EventDetails execute(UpdateEventCommand command) {
        promoters.requireActive(command.promoterId());
        if (!events.existsByIdAndPromoter(new EventId(command.eventId()), PromoterId.of(command.promoterId()))) {
            throw new EventNotFoundException(command.eventId());   // antes de subir nada
        }
        return sheets.withCover(command.sheet().coverImage(), cover -> transaction.execute(status -> update(command, cover)));
    }

    private EventDetails update(UpdateEventCommand command, AssetId cover) {
        Event event = ownedEvents.findForUpdate(command.eventId(), command.promoterId());
        event.assertEditable();
        sheets.apply(command.sheet(), cover, event);
        return lineups.of(events.save(event));
    }
}
