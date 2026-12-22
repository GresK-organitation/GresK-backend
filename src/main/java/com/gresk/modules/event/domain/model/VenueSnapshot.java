package com.gresk.modules.event.domain.model;

import com.gresk.shared.domain.id.VenueId;

import java.util.Objects;

/**
 * Snapshot inmutable del recinto elegido para este evento, congelado en el momento de crear o
 * editar la ficha de venta pública -- mismo motivo que {@code show.VenueBooking}: un evento se
 * anuncia con meses de antelación, así que si alguien edita después la ficha del recinto en el
 * catálogo global, un evento ya publicado no debe cambiar de dirección bajo los compradores.
 *
 * @param venueId {@code null} en los conciertos anteriores al catálogo de salas, que solo guardaron el nombre y la ciudad
 */
public record VenueSnapshot(VenueId venueId, String venueName, String street, String city,
                             String country, Double latitude, Double longitude) {

    public VenueSnapshot {
        Objects.requireNonNull(venueName, "VenueSnapshot venueName must not be null");
    }
}
