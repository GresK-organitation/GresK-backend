package com.gresk.modules.discovery.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;
import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.discovery.domain.model.SizeTier;

/** El artista ya está consolidado ({@link SizeTier#ESTABLISHED}) y no admite señales "Bring Them". */
public class ArtistNotEligibleForDemandException extends ConflictException {

    public ArtistNotEligibleForDemandException(ArtistId artistId, SizeTier tier) {
        super("ARTIST_NOT_ELIGIBLE_FOR_DEMAND", "Artist " + artistId.value() + " is not eligible for Bring Them (size tier: " + tier + ")");
    }

    public ArtistNotEligibleForDemandException(SizeTier tier) {
        super("ARTIST_NOT_ELIGIBLE_FOR_DEMAND", "Artist is not eligible for Bring Them (size tier: " + tier + ")");
    }
}
