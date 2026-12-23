package com.gresk.modules.artist.application.port.in.profile;

import com.gresk.modules.artist.domain.model.profile.ArtistSummary;

import java.util.Map;

public interface GetArtistSummariesUseCase {
    Map<String, ArtistSummary> execute(String promoterId);
}
