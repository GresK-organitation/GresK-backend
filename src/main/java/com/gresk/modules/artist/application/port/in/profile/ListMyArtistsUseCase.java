package com.gresk.modules.artist.application.port.in.profile;

import com.gresk.modules.artist.application.dto.profile.ArtistWithSummary;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** La cartera de una promotora por orden alfabético, con la actividad de cada artista. */
public interface ListMyArtistsUseCase {

    PageResult<ArtistWithSummary> execute(UUID promoterId, PageQuery page);
}
