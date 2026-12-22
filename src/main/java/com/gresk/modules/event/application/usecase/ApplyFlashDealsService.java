package com.gresk.modules.event.application.usecase;

import com.gresk.modules.event.application.port.in.ApplyFlashDealsUseCase;
import com.gresk.modules.event.domain.port.out.EventRepository;
import com.gresk.shared.domain.id.EventId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionOperations;

import java.time.Instant;
import java.util.stream.Stream;

/** Una transacción por evento: si uno falla, los demás se guardan igual. */
@Slf4j
@Service
@RequiredArgsConstructor
public class ApplyFlashDealsService implements ApplyFlashDealsUseCase {

    private final EventRepository events;
    private final TransactionOperations transaction;

    @Override
    public void execute() {
        Instant now = Instant.now();
        Stream.concat(events.findWithDiscountExpired(now).stream(), events.findWithDiscountDue(now).stream()).forEach(id -> {
            try {
                transaction.executeWithoutResult(status -> apply(id, now));
            } catch (RuntimeException e) {
                log.error("No se ha podido actualizar la rebaja del evento {}", id, e);
            }
        });
    }

    /** Relee el evento con bloqueo: desde la consulta, la promotora puede haber cambiado el precio o alguien haber comprado. */
    private void apply(EventId id, Instant now) {
        events.findByIdForUpdate(id).filter(event -> event.endDiscountIfExpired(now) || event.applyDiscountIfDue(now)).ifPresent(event -> {
            events.save(event);
            log.info("Rebaja {} en el evento {}", event.getFlashDeal() != null ? "activada" : "terminada", id);
        });
    }
}
