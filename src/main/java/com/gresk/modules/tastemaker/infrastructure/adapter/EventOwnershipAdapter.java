package com.gresk.modules.tastemaker.infrastructure.adapter;

import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.event.domain.port.out.EventRepository;
import com.gresk.modules.tastemaker.domain.port.out.EventOwnershipPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/**
 * Consulta el módulo event para resolver el promotor dueño de un evento.
 * Vive en tastemaker (el consumidor), no en event, para evitar
 * dependencias inversas.
 */
@Component
@RequiredArgsConstructor
public class EventOwnershipAdapter implements EventOwnershipPort {

    private final EventRepository eventRepository;

    @Override
    public Optional<UUID> findPromoterIdForEvent(UUID eventId) {
        return eventRepository.findById(EventId.of(eventId.toString()))
                .map(event -> event.getPromoterId().value());
    }
}
