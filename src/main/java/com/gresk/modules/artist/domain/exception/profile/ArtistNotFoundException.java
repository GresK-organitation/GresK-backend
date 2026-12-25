package com.gresk.modules.artist.domain.exception.profile;

import com.gresk.shared.domain.exception.NotFoundException;
import com.gresk.shared.domain.id.ArtistId;

public class ArtistNotFoundException extends NotFoundException {
    public ArtistNotFoundException(ArtistId artistId) {
        super("ARTIST_NOT_FOUND", "Artist not found: " + artistId.value());
    }
}
