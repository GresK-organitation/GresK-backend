package com.gresk.modules.venue.application.port.in;

import com.gresk.modules.venue.application.dto.VenueSearchResult;

import java.util.List;

/** Autocompletado del alta: primero las salas que ya existen y después sitios que aún no están en el catálogo. */
public interface SearchVenuesUseCase {

    List<VenueSearchResult> execute(String text);
}
