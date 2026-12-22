package com.gresk.modules.event.domain.port.out;

import java.util.Optional;
import java.util.UUID;

/** Datos de la sala que un evento copia al crearse o al cambiar de sala. */
public interface VenueCatalogQueryPort {
    Optional<VenueSummary> findVenueSummary(UUID venueId);

    record VenueSummary(UUID venueId, String name, String street, String city, String country,
                         Double latitude, Double longitude) {
    }
}
