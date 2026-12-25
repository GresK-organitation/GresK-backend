package com.gresk.modules.discovery.domain.port.out;

import com.gresk.modules.discovery.domain.model.profile.ArtistDiscoveryProfile;
import com.gresk.modules.discovery.domain.model.profile.SizeTier;
import com.gresk.shared.domain.id.ArtistId;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ArtistDiscoveryProfileRepository {

    /** Guarda el perfil; si el artista ya tenía uno, lo sustituye. */
    void save(ArtistDiscoveryProfile profile);

    Optional<ArtistDiscoveryProfile> findByArtistId(ArtistId artistId);

    /** Los que existan de esos, sin un orden concreto. */
    List<ArtistDiscoveryProfile> findAllByArtistIds(Collection<ArtistId> artistIds);

    /** El tamaño del artista; {@code NO_SPOTIFY} si aún no se ha calculado. */
    default SizeTier sizeTierOf(ArtistId artistId) {
        return findByArtistId(artistId).map(ArtistDiscoveryProfile::sizeTier).orElse(SizeTier.NO_SPOTIFY);
    }
}
