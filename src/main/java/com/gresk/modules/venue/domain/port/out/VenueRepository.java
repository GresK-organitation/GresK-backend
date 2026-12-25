package com.gresk.modules.venue.domain.port.out;

import com.gresk.modules.venue.domain.model.Venue;
import com.gresk.modules.venue.domain.model.valueobject.VerificationStatus;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.VenueId;

import java.util.Optional;

/** Catálogo de salas. */
public interface VenueRepository {

    Venue save(Venue venue);

    Optional<Venue> findById(VenueId id);

    boolean existsById(VenueId id);

    Optional<Venue> findByExternalPlaceId(String externalPlaceId);

    /**
     * Salas por nombre, en orden alfabético.
     *
     * @param text   parte del nombre o de la ciudad; vacío para todas
     * @param status solo las que estén en ese estado; {@code null} para todas
     */
    PageResult<Venue> search(String text, VerificationStatus status, PageQuery page);
}
