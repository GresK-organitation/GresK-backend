package com.gresk.modules.artist.domain.exception;

public class ArtistMetricsNotFoundException extends RuntimeException {
    public ArtistMetricsNotFoundException(String artistId) {
        super("No Spotify metrics snapshot found for artist: " + artistId);
    }
}
