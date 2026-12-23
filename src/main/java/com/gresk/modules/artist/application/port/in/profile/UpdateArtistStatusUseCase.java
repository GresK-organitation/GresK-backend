package com.gresk.modules.artist.application.port.in.profile;

import com.gresk.modules.artist.domain.model.profile.Artist;
import com.gresk.modules.artist.domain.model.profile.ArtistStatus;

public interface UpdateArtistStatusUseCase {
    Artist execute(String artistId, String promoterId, ArtistStatus status);
}
