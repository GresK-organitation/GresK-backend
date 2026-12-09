package com.gresk.modules.discovery.domain.port.out;

import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.discovery.domain.model.DemandSignal;
import com.gresk.modules.discovery.domain.model.valueobject.CitySlug;
import com.gresk.modules.user.domain.model.UserId;

import java.time.Instant;
import java.util.Optional;

public interface DemandSignalRepository {
    DemandSignal save(DemandSignal signal);

    /** Devuelve la señal del (artista, usuario) sea cual sea su estado — activa o retirada; nunca se borra en un toggle. */
    Optional<DemandSignal> findByArtistAndUser(ArtistId artistId, UserId userId);

    /** Solo para borrado real/GDPR — el toggle normal usa {@link DemandSignal#withdraw()} + {@link #save}. */
    void delete(DemandSignal signal);

    /** Cuenta solo señales ACTIVAS — para no inflar community/momentum score con votos retirados. */
    long countByArtist(ArtistId artistId);

    /** Cuenta solo señales ACTIVAS levantadas por primera vez en el periodo — ver {@link #countByArtist}. */
    long countByArtistAndPeriod(ArtistId artistId, Instant from, Instant to);

    long countActiveByArtist(ArtistId artistId);

    long countActiveByArtistAndCity(ArtistId artistId, CitySlug citySlug);

    long countRaisedByUserSince(UserId userId, Instant since);

    boolean existsActiveByArtistAndUser(ArtistId artistId, UserId userId);

    Optional<CitySlug> topCityByArtist(ArtistId artistId);
}
