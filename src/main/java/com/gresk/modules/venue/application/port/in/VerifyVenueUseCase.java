package com.gresk.modules.venue.application.port.in;

import com.gresk.modules.venue.domain.model.Venue;

import java.util.UUID;

/** Marca la ficha como revisada: desde entonces solo la edita el equipo de Gresk. */
public interface VerifyVenueUseCase {

    Venue execute(UUID venueId, UUID adminId);
}
