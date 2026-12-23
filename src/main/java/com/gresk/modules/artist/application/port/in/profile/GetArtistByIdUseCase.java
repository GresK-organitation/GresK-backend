package com.gresk.modules.artist.application.port.in.profile;

import com.gresk.modules.artist.domain.model.profile.Artist;

public interface GetArtistByIdUseCase {
    Artist execute(String artistId, String promoterId);
}
