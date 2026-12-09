package com.gresk.modules.event.domain.port.out;

import java.util.Optional;
import java.util.UUID;

/**
 * Puerto de solo lectura hacia el módulo {@code venue}. {@code event} no depende del agregado
 * {@code Venue} ni de su repositorio: solo necesita resolver el snapshot de un recinto al crear
 * o editar la ficha de venta pública -- mismo patrón anti-corrupción que
 * {@code show.VenueTechnicalFileQueryPort}, duplicado aquí (en vez de compartido) para no
 * arriesgar el código de {@code show}, que ya funciona en producción.
 */
public interface VenueCatalogQueryPort {
    Optional<VenueSummary> findVenueSummary(UUID venueId);

    record VenueSummary(UUID venueId, String name, String street, String city, String country,
                         Double latitude, Double longitude) {
    }
}
