package com.gresk.modules.artist.domain.port.out.profile;

import com.gresk.modules.artist.domain.model.profile.Artist;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/** Los artistas. Cada uno es de la promotora que lo dio de alta. */
public interface ArtistRepository {

    Artist save(Artist artist);

    Optional<Artist> findById(ArtistId id);

    /** Lo bloquea hasta que termina la transacción. */
    Optional<Artist> findByIdForUpdate(ArtistId id);

    Optional<Artist> findByIdAndPromoterId(ArtistId id, PromoterId promoterId);

    /** Los que existan de esos, sin un orden concreto. */
    List<Artist> findAllById(Collection<ArtistId> ids);

    boolean existsByIdAndPromoterId(ArtistId id, PromoterId promoterId);

    List<Artist> findAllByPromoterId(PromoterId promoterId);

    boolean existsByContactAndPromoterId(String contact, PromoterId promoterId);

    /** Artistas cuyo nombre contiene el texto, sin distinguir mayúsculas. */
    List<ArtistId> findIdsByName(String text, int limit);

    List<ArtistId> findAllIds();

    List<Artist> findAllWithSpotifyId();

    /** Todos los artistas del catálogo, sin acotar por promotora. */
    List<Artist> findAll();

    void deleteById(ArtistId id);
}
