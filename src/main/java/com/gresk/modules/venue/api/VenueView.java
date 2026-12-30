package com.gresk.modules.venue.api;

import java.util.UUID;

/** Datos de una sala que otros módulos muestran o copian. Las coordenadas son {@code null} si no se conocen. */
public record VenueView(UUID id, String name, String street, String city, String country, Double latitude, Double longitude,
                        boolean active, boolean verified) {}
