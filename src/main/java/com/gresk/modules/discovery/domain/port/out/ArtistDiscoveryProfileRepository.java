package com.gresk.modules.discovery.domain.port.out;

import com.gresk.modules.discovery.domain.model.profile.ArtistDiscoveryProfile;
import com.gresk.shared.domain.id.ArtistId;

import java.util.Optional;

public interface ArtistDiscoveryProfileRepository {
    ArtistDiscoveryProfile save(ArtistDiscoveryProfile profile);
    Optional<ArtistDiscoveryProfile> findByArtistId(ArtistId artistId);
}
