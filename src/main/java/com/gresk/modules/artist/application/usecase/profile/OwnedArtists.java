package com.gresk.modules.artist.application.usecase.profile;

import com.gresk.modules.artist.domain.exception.profile.ArtistNotFoundException;
import com.gresk.modules.artist.domain.model.profile.Artist;
import com.gresk.modules.artist.domain.port.out.profile.ArtistRepository;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Los artistas de la promotora que hace la petición. Uno ajeno es, para ella, como si no existiera. */
@Component
@RequiredArgsConstructor
public class OwnedArtists {

    private final ArtistRepository artists;

    public Artist find(UUID artistId, UUID promoterId) {
        ArtistId id = ArtistId.of(artistId);
        return artists.findByIdAndPromoterId(id, PromoterId.of(promoterId)).orElseThrow(() -> new ArtistNotFoundException(id));
    }

    /** Lo bloquea hasta que termina la transacción. */
    public Artist findForUpdate(UUID artistId, UUID promoterId) {
        ArtistId id = ArtistId.of(artistId);
        return artists.findByIdForUpdate(id).filter(artist -> artist.getPromoterId().equals(PromoterId.of(promoterId)))
                .orElseThrow(() -> new ArtistNotFoundException(id));
    }

    /** Comprueba que el artista es suyo sin cargarlo. */
    public ArtistId require(UUID artistId, UUID promoterId) {
        ArtistId id = ArtistId.of(artistId);
        if (!artists.existsByIdAndPromoterId(id, PromoterId.of(promoterId))) throw new ArtistNotFoundException(id);
        return id;
    }
}
