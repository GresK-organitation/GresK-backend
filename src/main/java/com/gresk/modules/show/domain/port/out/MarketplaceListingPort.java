package com.gresk.modules.show.domain.port.out;

import com.gresk.shared.domain.FileUpload;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Puerto anti-corrupción hacia el módulo {@code event} (el listado público de venta de
 * entradas). {@code show} nunca conoce el modelo interno del módulo {@code event} (ni al
 * revés) -- el adaptador de infraestructura traduce estas llamadas a
 * {@code event.CreateEventUseCase}/{@code event.UpdateEventUseCase}/{@code event.PublishEventUseCase}.
 *
 * Se parte deliberadamente en dos operaciones: {@link #saveDraftListing} se invoca cada vez
 * que el promotor rellena o edita la ficha de venta pública en el formulario único de creación
 * (en cualquier estado que permita {@code Show.attachListingDraft}, mucho antes de
 * {@code CONFIRMADO}); {@link #publish} se invoca únicamente en la transición
 * {@code CONFIRMADO -> EN_VENTA}, sobre un listado que ya existe.
 */
public interface MarketplaceListingPort {

    /** Crea el listado en {@code DRAFT} si {@code existingMarketplaceEventId} es null, o lo actualiza si no. Nunca publica. */
    UUID saveDraftListing(SaveDraftListingRequest request);

    /** Publica un listado ya existente. No crea nada -- lanza si el id no existe o no pertenece al promotor. */
    void publish(UUID marketplaceEventId, String promoterId);

    /** Lee el estado actual de un listado -- usado por {@code DuplicateShowService} para clonarlo. */
    java.util.Optional<DraftListingSnapshot> findDraftListing(UUID marketplaceEventId, String promoterId);

    record DraftListingSnapshot(
            Set<String> genres,
            BigDecimal ticketPrice,
            String currency,
            Integer totalCapacity,
            String venueId,
            String description,
            List<String> artistIds
    ) {
    }

    record SaveDraftListingRequest(
            UUID showId,
            UUID existingMarketplaceEventId,   // null = crear; no-null = actualizar
            String promoterId,
            String title,
            Set<String> genres,
            Instant eventDate,
            BigDecimal ticketPrice,
            String currency,
            Integer totalCapacity,
            String venueId,
            String description,
            FileUpload coverImageFile,
            List<String> artistIds
    ) {
    }
}
