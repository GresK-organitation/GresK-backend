package com.gresk.modules.discovery.domain.port.out;

import com.gresk.modules.discovery.domain.model.collection.UserArtistDiscovery;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** Los artistas que ha descubierto cada persona. */
public interface UserArtistDiscoveryRepository {

    void save(UserArtistDiscovery discovery);

    Optional<UserArtistDiscovery> find(UserId userId, ArtistId artistId);

    /** Los últimos primero. */
    List<UserArtistDiscovery> findAllByUser(UserId userId);

    long countDiscoveredSince(UserId userId, Instant since);
}
