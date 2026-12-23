package com.gresk.modules.artist.domain.exception.metrics;

import com.gresk.shared.domain.exception.NotFoundException;

public class ArtistTractionNotFoundException extends NotFoundException {
    public ArtistTractionNotFoundException(String artistId) {
        super("ARTIST_TRACTION_NOT_FOUND", "No traction snapshot found for artist: " + artistId);
    }
}
