package com.gresk.modules.venue.domain.port.out;

import java.util.List;
import java.util.Optional;

/**
 * Puerto hacia un proveedor externo de geocoding (Google Places). Se usa para autocompletar
 * direcciones al dar de alta un recinto y para deduplicar: el {@code externalPlaceId} devuelto
 * es el identificador estable que {@code Venue} guarda para no registrar dos veces el mismo
 * sitio físico.
 */
public interface VenueGeocodingPort {

    List<GeocodingCandidate> autocomplete(String query);

    Optional<GeocodingCandidate> resolve(String externalPlaceId);

    record GeocodingCandidate(
            String externalPlaceId,
            String name,
            String street,
            String city,
            String country,
            Double latitude,
            Double longitude
    ) {
    }
}
