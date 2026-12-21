package com.gresk.modules.artist.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class ArtistNotFoundException extends NotFoundException {
    public ArtistNotFoundException(String artistId) {
        super("ARTIST_NOT_FOUND", "Artist not found: " + artistId);
    }
}
