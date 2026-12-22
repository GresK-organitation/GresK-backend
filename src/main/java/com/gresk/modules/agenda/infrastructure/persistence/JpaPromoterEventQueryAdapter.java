package com.gresk.modules.agenda.infrastructure.persistence;

import com.gresk.modules.agenda.domain.model.AgendaGresKEvent;
import com.gresk.modules.agenda.domain.port.out.PromoterEventQueryPort;
import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

/**
 * Implementación del puerto PromoterEventQueryPort que consulta directamente
 * el repositorio JPA del módulo event. La dependencia es exclusivamente a
 * nivel de infraestructura — el dominio de agenda no conoce el dominio de event.
 */
@Component
@RequiredArgsConstructor
public class JpaPromoterEventQueryAdapter implements PromoterEventQueryPort {

    private final EventApi events;

    @Override
    public List<AgendaGresKEvent> findByPromoterAndDateRange(PromoterId promoterId, Instant from, Instant to) {
        return events.findByPromoter(promoterId.value(), from, to).stream().map(JpaPromoterEventQueryAdapter::toAgendaItem).toList();
    }

    private static AgendaGresKEvent toAgendaItem(EventView event) {
        return new AgendaGresKEvent(event.id().toString(), event.title(), event.date(), event.status().name(), event.genresText(),
                event.city(), event.venueName(), event.soldPercentage());
    }
}
