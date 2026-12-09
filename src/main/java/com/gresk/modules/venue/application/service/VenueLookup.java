package com.gresk.modules.venue.application.service;

import com.gresk.modules.venue.domain.exception.VenueNotEditableException;
import com.gresk.modules.venue.domain.exception.VenueNotFoundException;
import com.gresk.modules.venue.domain.model.Venue;
import com.gresk.modules.venue.domain.model.VenueId;
import com.gresk.modules.venue.domain.port.out.VenueRepositoryPort;

/** Helper interno: evita repetir el find-or-404 en cada servicio del catálogo global. */
final class VenueLookup {

    private VenueLookup() {
    }

    /** Solo el equipo de Gresk (o la promotora que lo propuso, mientras esté pendiente) edita la ficha técnica. */
    static Venue findEditableOrThrow(VenueRepositoryPort repository, String venueId,
                                      String requesterId, boolean requesterIsAdmin) {
        Venue venue = findOrThrow(repository, venueId);
        if (!venue.canTechnicalSheetBeEditedBy(requesterId, requesterIsAdmin)) {
            throw new VenueNotEditableException(venueId);
        }
        return venue;
    }

    static Venue findOrThrow(VenueRepositoryPort repository, String venueId) {
        return repository.findById(VenueId.of(venueId))
                .orElseThrow(() -> new VenueNotFoundException(venueId));
    }
}
