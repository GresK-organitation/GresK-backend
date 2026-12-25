package com.gresk.modules.discovery.domain.exception;

import com.gresk.modules.discovery.domain.model.profile.SizeTier;
import com.gresk.shared.domain.exception.ConflictException;

/** El artista ya es demasiado conocido para que se le pida con «Bring Them». */
public class ArtistNotEligibleForDemandException extends ConflictException {

    public ArtistNotEligibleForDemandException(SizeTier tier) {
        super("ARTIST_NOT_ELIGIBLE_FOR_DEMAND", "No se puede pedir a un artista de tamaño " + tier);
    }
}
