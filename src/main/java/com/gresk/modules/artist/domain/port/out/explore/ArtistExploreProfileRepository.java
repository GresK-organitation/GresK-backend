package com.gresk.modules.artist.domain.port.out.explore;

import com.gresk.modules.artist.domain.model.explore.ArtistExploreProfile;
import com.gresk.shared.domain.id.ArtistId;

import java.util.Optional;

public interface ArtistExploreProfileRepository {

    Optional<ArtistExploreProfile> findByArtistId(ArtistId artistId);

    void save(ArtistId artistId, ArtistExploreProfile profile);
}
