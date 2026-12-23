package com.gresk.modules.artist.domain.exception.metrics;

import com.gresk.shared.domain.exception.NotFoundException;

public class ArtistMetricsNotFoundException extends NotFoundException {
    public ArtistMetricsNotFoundException(String artistId) {
        super("ARTIST_METRICS_NOT_FOUND", "No Spotify metrics snapshot found for artist: " + artistId);
    }
}
