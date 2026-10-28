package com.gresk.modules.artist.application.port.in;

import com.gresk.modules.artist.domain.model.Artist;
import com.gresk.modules.artist.domain.model.valueobject.ArtistStatus;

public interface UpdateArtistStatusPort {
    Artist execute(String artistId, String promoterId, ArtistStatus status);
}
