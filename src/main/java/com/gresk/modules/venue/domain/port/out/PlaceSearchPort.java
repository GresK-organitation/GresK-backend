package com.gresk.modules.venue.domain.port.out;

import java.util.List;

/** Buscador externo de sitios, para dar de alta una sala sin escribir su dirección a mano. */
public interface PlaceSearchPort {

    /** Sitios que encajan con el texto. Vacío si no hay ninguno, si no está configurado o si no responde: nunca falla. */
    List<Place> search(String text);

    /** {@code externalPlaceId} identifica siempre el mismo sitio físico: con él se evitan salas repetidas. */
    record Place(String externalPlaceId, String name, String street, String city, String country, Double latitude, Double longitude) {}
}
