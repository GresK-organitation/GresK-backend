package com.gresk.modules.discovery.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class ArtistDiscoveryProfileNotFoundException extends NotFoundException {
    public ArtistDiscoveryProfileNotFoundException(String message) {
        super("ARTIST_NOT_FOUND", message);
    }
}
