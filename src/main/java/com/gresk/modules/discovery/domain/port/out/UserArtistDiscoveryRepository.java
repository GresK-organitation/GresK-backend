package com.gresk.modules.discovery.domain.port.out;

import com.gresk.modules.discovery.domain.model.collection.UserArtistDiscovery;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;

import java.time.Instant;
import java.util.Optional;

/** Los artistas que ha descubierto cada persona. */
public interface UserArtistDiscoveryRepository {

    void save(UserArtistDiscovery discovery);

    Optional<UserArtistDiscovery> find(UserId userId, ArtistId artistId);

    /** Los últimos primero. */
    PageResult<UserArtistDiscovery> findByUser(UserId userId, PageQuery page);

    long countDiscoveredSince(UserId userId, Instant since);
}
