package com.gresk.modules.event.api;

import com.gresk.shared.domain.FileUpload;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** La ficha de venta de una producción, que gestiona el módulo {@code show}. */
public interface EventListingApi {

    /** Crea el evento en borrador y devuelve su id. */
    UUID create(EventListing listing);

    /**
     * Sustituye la ficha de un evento ya creado. Los campos a {@code null} no se tocan.
     *
     * @throws com.gresk.shared.domain.exception.NotFoundException {@code EVENT_NOT_FOUND} si no existe o es de otra promotora
     */
    void update(UUID eventId, EventListing listing);

    /**
     * Abre la venta.
     *
     * @throws com.gresk.shared.domain.exception.BusinessRuleException {@code INCOMPLETE_EVENT} si falta algún dato, o
     *         {@code INVALID_EVENT_TRANSITION} si no es un borrador
     */
    void publish(UUID eventId, UUID promoterId);

    /**
     * Cancela el evento, también si ya se dio por terminado sin haberse hecho. Sus entradas se cancelan y las pagadas quedan por
     * devolver. Repetirlo no hace nada.
     */
    void cancel(UUID eventId, UUID promoterId);

    /** @param coverImage {@code null} para no cambiar la que haya */
    record EventListing(UUID promoterId, String title, String description, List<String> genres, BigDecimal price, String currency,
                        Integer totalCapacity, Instant eventDate, UUID venueId, List<UUID> artistIds, FileUpload coverImage) {}
}
