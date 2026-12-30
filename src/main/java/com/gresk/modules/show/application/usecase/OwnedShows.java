package com.gresk.modules.show.application.usecase;

import com.gresk.modules.show.domain.exception.ShowNotFoundException;
import com.gresk.modules.show.domain.model.Show;
import com.gresk.modules.show.domain.model.ShowId;
import com.gresk.modules.show.domain.model.ShowLogEntry;
import com.gresk.modules.show.domain.model.ShowStatus;
import com.gresk.modules.show.domain.port.out.ShowLogRepository;
import com.gresk.modules.show.domain.port.out.ShowRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.function.Consumer;

/** Busca las producciones de una promotora y les cambia el estado, dejando constancia en la bitácora. */
@Component
@RequiredArgsConstructor
class OwnedShows {

    private final ShowRepository shows;
    private final ShowLogRepository log;

    /** Si es de otra promotora, como si no existiera. */
    Show find(UUID showId, UUID promoterId) {
        return shows.findByIdAndPromoter(new ShowId(showId), PromoterId.of(promoterId))
                .orElseThrow(() -> new ShowNotFoundException(showId));
    }

    Show changeStatus(UUID showId, UUID promoterId, Consumer<Show> change) {
        return changeStatus(find(showId, promoterId), promoterId.toString(), change);
    }

    Show changeStatus(Show show, String actor, Consumer<Show> change) {
        ShowStatus from = show.getStatus();
        change.accept(show);
        Show saved = shows.save(show);
        log.save(ShowLogEntry.statusChange(saved.getId(), actor, from, saved.getStatus()));
        return saved;
    }
}
