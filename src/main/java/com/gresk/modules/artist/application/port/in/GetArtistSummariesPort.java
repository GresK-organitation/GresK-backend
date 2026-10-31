package com.gresk.modules.artist.application.port.in;

import com.gresk.modules.artist.domain.model.ArtistSummary;

import java.util.Map;

public interface GetArtistSummariesPort {
    Map<String, ArtistSummary> execute(String promoterId);
}
