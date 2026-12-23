package com.gresk.modules.artist.domain.port.out.profile;

import com.gresk.modules.artist.domain.model.profile.Artist;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;

import java.util.List;
import java.util.Optional;

public interface ArtistRepository {

    Artist save(Artist artist);

    Optional<Artist> findById(ArtistId id);

    Optional<Artist> findByIdAndPromoterId(ArtistId id, PromoterId promoterId);

    List<Artist> findAllByPromoterId(PromoterId promoterId);

    boolean existsByContactAndPromoterId(String contact, PromoterId promoterId);

    List<Artist> findAllWithSpotifyId();

    /** Todos los artistas del catálogo, sin acotar por promotora — usado por Discovery. */
    List<Artist> findAll();

    void deleteById(ArtistId id);
}
