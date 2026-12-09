package com.gresk.modules.event.infrastructure.venue;

import com.gresk.modules.event.domain.port.out.VenueCatalogQueryPort;
import com.gresk.modules.venue.domain.model.VenueId;
import com.gresk.modules.venue.domain.port.out.VenueRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/**
 * Adaptador anti-corrupción: {@code event} solo ve {@link VenueCatalogQueryPort}, nunca el
 * agregado {@code Venue} ni su repositorio directamente. Único punto de la base de código que
 * traduce entre ambos módulos para el caso de uso de {@code event}.
 */
@Component
@RequiredArgsConstructor
public class VenueCatalogQueryAdapter implements VenueCatalogQueryPort {

    private final VenueRepositoryPort venueRepository;

    @Override
    public Optional<VenueSummary> findVenueSummary(UUID venueId) {
        return venueRepository.findById(new VenueId(venueId))
                .map(v -> new VenueSummary(
                        venueId, v.getName(),
                        v.getAddress() != null ? v.getAddress().street()       : null,
                        v.getAddress() != null ? v.getAddress().city().value() : null,
                        v.getAddress() != null ? v.getAddress().country()      : null,
                        v.getCoordinates() != null ? v.getCoordinates().latitude()  : null,
                        v.getCoordinates() != null ? v.getCoordinates().longitude() : null
                ));
    }
}
