package com.gresk.modules.show.application.usecase;

import com.gresk.modules.event.api.EventListingApi;
import com.gresk.modules.show.application.command.CancelShowCommand;
import com.gresk.modules.show.application.port.in.CancelShowUseCase;
import com.gresk.modules.show.domain.model.Show;
import com.gresk.modules.show.domain.model.ShowLogEntry;
import com.gresk.modules.show.domain.model.valueobject.LogEntryType;
import com.gresk.modules.show.domain.port.out.ShowLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CancelShowService implements CancelShowUseCase {

    private final OwnedShows ownedShows;
    private final ShowLogRepository log;
    private final EventListingApi listings;

    @Override
    public Show execute(CancelShowCommand command) {
        String reason = command.reason();
        Show show = ownedShows.changeStatus(command.showId(), command.promoterId(), found -> {
            found.cancel(reason);
            if (found.getLinkedMarketplaceEventId() != null) {
                listings.cancel(found.getLinkedMarketplaceEventId(), command.promoterId());
            }
        });
        if (reason != null && !reason.isBlank()) {
            log.save(ShowLogEntry.record(show.getId(), LogEntryType.DECISION, command.promoterId().toString(),
                    "Motivo de cancelación: " + reason, null, List.of()));
        }
        return show;
    }
}
