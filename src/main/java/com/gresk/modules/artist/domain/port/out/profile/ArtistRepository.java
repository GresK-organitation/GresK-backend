package com.gresk.modules.artist.domain.port.out.profile;

import com.gresk.modules.artist.domain.model.profile.Artist;
import com.gresk.modules.artist.domain.model.profile.ArtistContact;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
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

    /** Por orden alfabético. */
    PageResult<Artist> findByPromoterId(PromoterId promoterId, PageQuery page);

    boolean existsByIdAndPromoterId(ArtistId id, PromoterId promoterId);

    boolean existsByContactAndPromoterId(ArtistContact contact, PromoterId promoterId);

    /** Si esa promotora ya tiene un artista con ese perfil de Spotify. */
    boolean existsOnSpotify(String spotifyArtistId, PromoterId promoterId);

    /** Artistas cuyo nombre contiene el texto, sin distinguir mayúsculas. */
    List<ArtistId> findIdsByName(String text, int limit);

    /** Todo el catálogo. Solo los ids, para recorrerlo de uno en uno sin cargarlo entero. */
    List<ArtistId> findAllIds();

    /** Los vinculados a un perfil de Spotify. Solo los ids, como {@link #findAllIds()}. */
    List<ArtistId> findIdsOnSpotify();

    void deleteById(ArtistId id);

    /** Los de esa promotora cuyo nombre contiene el texto, sin distinguir mayúsculas y por orden alfabético. */
    List<Artist> searchOwned(PromoterId promoterId, String text, int limit);
}
