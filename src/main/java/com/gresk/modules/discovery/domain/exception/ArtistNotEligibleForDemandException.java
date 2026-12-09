package com.gresk.modules.discovery.domain.exception;

import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.discovery.domain.model.SizeTier;

/** El artista ya está consolidado ({@link SizeTier#ESTABLISHED}) y no admite señales "Bring Them". */
public class ArtistNotEligibleForDemandException extends RuntimeException {

    public ArtistNotEligibleForDemandException(ArtistId artistId, SizeTier tier) {
        super("Artist " + artistId.value() + " is not eligible for Bring Them (size tier: " + tier + ")");
    }

    public ArtistNotEligibleForDemandException(SizeTier tier) {
        super("Artist is not eligible for Bring Them (size tier: " + tier + ")");
    }
}
