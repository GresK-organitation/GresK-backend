package com.gresk.modules.artist.domain.port.out;

import com.gresk.modules.artist.domain.model.ArtistExploreProfile;
import com.gresk.modules.artist.domain.model.valueobject.ArtistId;

import java.util.Optional;

public interface ArtistExploreProfileRepositoryPort {

    Optional<ArtistExploreProfile> findByArtistId(ArtistId artistId);

    void save(ArtistId artistId, ArtistExploreProfile profile);
}
