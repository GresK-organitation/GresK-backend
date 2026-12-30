package com.gresk.modules.show.application.usecase;

import com.gresk.modules.show.application.port.in.ExpireShowHoldsUseCase;
import com.gresk.modules.show.domain.model.Show;
import com.gresk.modules.show.domain.model.ShowId;
import com.gresk.modules.show.domain.model.ShowLogEntry;
import com.gresk.modules.show.domain.port.out.ShowRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionOperations;

import java.time.Instant;

/** Una transacción por producción: si una falla, las demás caducan igual. */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExpireShowHoldsService implements ExpireShowHoldsUseCase {

    private final ShowRepository shows;
    private final OwnedShows ownedShows;
    private final TransactionOperations transaction;

    @Override
    public void execute() {
        Instant now = Instant.now();
        for (ShowId id : shows.findWithHoldExpired(now)) {
            try {
                transaction.executeWithoutResult(status -> expire(id, now));
            } catch (RuntimeException e) {
                log.error("No se ha podido caducar la opción de la producción {}", id, e);
            }
        }
    }

    /** Se vuelve a leer: mientras tanto han podido confirmarla o cancelarla. */
    private void expire(ShowId id, Instant now) {
        shows.findById(id).filter(show -> show.hasExpiredHold(now))
                .ifPresent(show -> ownedShows.changeStatus(show, ShowLogEntry.SYSTEM, Show::expireHold));
    }
}
