package com.gresk.modules.event.api;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Lo que otros módulos necesitan saber de un evento. */
public interface EventApi {

    /** En cualquier estado, también en borrador. */
    Optional<EventView> find(UUID eventId);

    /** @throws com.gresk.shared.domain.exception.NotFoundException {@code EVENT_NOT_FOUND} si no existe */
    EventView get(UUID eventId);

    /**
     * El evento de una promotora.
     *
     * @throws com.gresk.shared.domain.exception.NotFoundException {@code EVENT_NOT_FOUND} si no existe o es de otra
     */
    EventView getOwned(UUID eventId, UUID promoterId);

    /** Si el evento existe y es de esa promotora. */
    default boolean isOwnedBy(UUID eventId, UUID promoterId) {
        return find(eventId).filter(event -> event.promoterId().equals(promoterId)).isPresent();
    }

    /** Los que existan de esos, por id. */
    Map<UUID, EventView> findAll(Collection<UUID> eventIds);

    boolean exists(UUID eventId);

    /** Los que están a la venta o agotados y empiezan entre las dos fechas ({@code to} excluida), de cualquier promotora y por fecha. */
    List<EventView> findAnnounced(Instant from, Instant to);

    /** Los de la promotora entre las dos fechas ({@code to} excluida), en cualquier estado y por fecha. */
    List<EventView> findByPromoter(UUID promoterId, Instant from, Instant to);
}
