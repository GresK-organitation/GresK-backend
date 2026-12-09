package com.gresk.modules.event.domain.port.out;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Puerto anti-corrupción que desacopla {@code event} del módulo {@code artist}.
 * Su implementación en infraestructura consulta el repositorio JPA del módulo artist
 * directamente (infra-a-infra), nunca el aggregate {@code Artist} desde el dominio --
 * mismo patrón que {@code booking.BookingArtistQueryPort}.
 */
public interface EventArtistQueryPort {

    /** Resolución en bloque (evita N+1 al construir {@code EventResponse.artists}). */
    Map<UUID, ArtistSummary> findArtistSummaries(Set<UUID> artistIds);

    /** {@code imageAssetId} es el id crudo del asset -- resolverlo a URL es responsabilidad del caller. */
    record ArtistSummary(UUID artistId, String name, String imageAssetId) {
    }
}
