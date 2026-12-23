package com.gresk.modules.discovery.domain.port.out;

import com.gresk.modules.discovery.domain.model.demand.DemandSignal;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.valueobject.CitySlug;

import java.time.Instant;
import java.util.Optional;

/** Los votos de «Bring Them». Retirar un voto no lo borra. */
public interface DemandSignalRepository {

    void save(DemandSignal signal);

    /** El voto de esa persona, activo o retirado. */
    Optional<DemandSignal> find(ArtistId artistId, UserId userId);

    long countActive(ArtistId artistId);

    long countActiveInCity(ArtistId artistId, CitySlug city);

    /** Votos que siguen activos y se dieron por primera vez en ese periodo. */
    long countActiveFirstRaisedBetween(ArtistId artistId, Instant from, Instant to);

    /** Los votos que ha dado esa persona desde entonces, también los que ha retirado. */
    long countRaisedByUserSince(UserId userId, Instant since);

    boolean existsActive(ArtistId artistId, UserId userId);
}
