package com.gresk.modules.venue.application.usecase;

import com.gresk.modules.venue.domain.exception.VenueNotEditableException;
import com.gresk.modules.venue.domain.exception.VenueNotFoundException;
import com.gresk.modules.venue.domain.model.Venue;
import com.gresk.modules.venue.domain.model.VenueEditor;
import com.gresk.modules.venue.domain.port.out.VenueRepository;
import com.gresk.shared.domain.id.VenueId;

import java.util.UUID;

/** Busca la sala de un caso de uso y comprueba que se puede editar. */
final class VenueLookup {

    private VenueLookup() {}

    static Venue find(VenueRepository venues, UUID venueId) {
        VenueId id = new VenueId(venueId);
        return venues.findById(id).orElseThrow(() -> new VenueNotFoundException(id));
    }

    static Venue findEditable(VenueRepository venues, UUID venueId, VenueEditor editor) {
        Venue venue = find(venues, venueId);
        if (!venue.canBeEditedBy(editor)) throw new VenueNotEditableException(venue.getId());
        return venue;
    }
}
