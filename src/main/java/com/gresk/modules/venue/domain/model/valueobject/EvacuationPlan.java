package com.gresk.modules.venue.domain.model.valueobject;

import com.gresk.modules.venue.domain.exception.InvalidVenueDataException;
import com.gresk.shared.domain.valueobject.AssetId;

import java.time.LocalDate;

/** Plano de evacuación vigente y el aforo que certifica, requerido por protección civil. */
public record EvacuationPlan(AssetId documentAsset, int certifiedCapacity, LocalDate lastReviewedAt, String reviewedBy) {

    public EvacuationPlan {
        if (documentAsset == null || documentAsset.isEmpty()) {
            throw new InvalidVenueDataException("El plan de evacuación necesita su documento.");
        }
        if (certifiedCapacity < 1) {
            throw new InvalidVenueDataException("El aforo certificado debe ser de al menos 1 persona.");
        }
        if (lastReviewedAt == null) {
            throw new InvalidVenueDataException("Falta la fecha de la última revisión del plan de evacuación.");
        }
    }
}
