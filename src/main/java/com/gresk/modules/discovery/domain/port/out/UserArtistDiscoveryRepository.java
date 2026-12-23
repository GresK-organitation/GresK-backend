package com.gresk.modules.discovery.domain.port.out;

import com.gresk.modules.discovery.domain.model.collection.UserArtistDiscovery;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface UserArtistDiscoveryRepository {
    UserArtistDiscovery save(UserArtistDiscovery discovery);
    Optional<UserArtistDiscovery> findByUserAndArtist(UserId userId, ArtistId artistId);
    /** Más recientes primero. */
    List<UserArtistDiscovery> findAllByUser(UserId userId);
    long countCreatedByUserSince(UserId userId, Instant since);
}
