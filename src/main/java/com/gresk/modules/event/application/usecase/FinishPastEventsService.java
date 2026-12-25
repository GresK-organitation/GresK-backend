package com.gresk.modules.event.application.usecase;

import com.gresk.modules.event.application.port.in.FinishPastEventsUseCase;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.port.out.EventRepository;
import com.gresk.shared.domain.id.EventId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionOperations;

import java.time.Instant;

/** Una transacción por evento: si uno falla, los demás se guardan igual. */
@Slf4j
@Service
@RequiredArgsConstructor
public class FinishPastEventsService implements FinishPastEventsUseCase {

    private final EventRepository events;
    private final TransactionOperations transaction;

    @Override
    public void execute() {
        Instant now = Instant.now();
        for (EventId id : events.findStartedBefore(now.minus(Event.MAX_LENGTH))) {
            try {
                transaction.executeWithoutResult(status -> finish(id, now));
            } catch (RuntimeException e) {
                log.error("No se ha podido dar por terminado el evento {}", id, e);
            }
        }
    }

    /** Relee el evento con bloqueo: desde la consulta, la promotora puede haberlo aplazado o cancelado. */
    private void finish(EventId id, Instant now) {
        events.findByIdForUpdate(id).filter(event -> event.finishIfOver(now)).ifPresent(event -> {
            events.save(event);
            log.info("Evento {} terminado", id);
        });
    }
}
