package com.gresk.modules.event.application.usecase;

import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.event.domain.port.out.EventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Aplica el flash deal a un único evento en su propia transacción.
 *
 * Bean separado de ApplyFlashDealsUseCase para que @Transactional funcione
 * correctamente a través del proxy de Spring AOP (no se puede anotar un
 * método privado ni una llamada interna con @Transactional).
 *
 * Si este evento falla, solo se revierte su transacción; el resto de
 * candidatos procesados por el scheduler no se ven afectados.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ApplySingleFlashDealUseCase {

    private final EventRepository eventRepository;

    @Transactional
    public void execute(EventId id) {
        // Se relee con bloqueo: la promotora puede haber cambiado el precio, o alguien haber
        // comprado, entre la consulta del scheduler y este momento.
        Event event = eventRepository.findByIdForUpdate(id).orElse(null);
        if (event == null) return;

        Instant now = Instant.now();
        if (event.endDiscountIfExpired(now)) {
            eventRepository.save(event);
            log.info("Discount ended for event {}", id.value());
        } else if (event.applyDiscountIfDue(now)) {
            eventRepository.save(event);
            log.info("Discount applied to event {} ({}% off)", id.value(), event.getFlashDealDiscountPercent());
        }
    }
}
