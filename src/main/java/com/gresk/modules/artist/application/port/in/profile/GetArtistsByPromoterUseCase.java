package com.gresk.modules.artist.application.port.in.profile;

import com.gresk.modules.artist.domain.model.profile.Artist;

import java.util.List;

public interface GetArtistsByPromoterUseCase {
    List<Artist> execute(String promoterId);
}
