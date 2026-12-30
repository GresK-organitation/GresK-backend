package com.gresk.modules.artist.application.usecase.epk;

import com.gresk.modules.artist.application.usecase.profile.OwnedArtists;
import com.gresk.modules.artist.domain.exception.epk.EpkAssetNotFoundException;
import com.gresk.modules.artist.domain.model.epk.EpkAsset;
import com.gresk.modules.artist.domain.model.epk.EpkAssetId;
import com.gresk.modules.artist.domain.port.out.epk.EpkAssetRepository;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Los materiales de los artistas de la promotora que hace la petición. */
@Component
@RequiredArgsConstructor
class OwnedEpkAssets {

    private final OwnedArtists artists;
    private final EpkAssetRepository assets;

    EpkAsset find(UUID artistId, UUID epkAssetId, UUID promoterId) {
        ArtistId owned = artists.require(artistId, promoterId);
        EpkAssetId id = EpkAssetId.of(epkAssetId);
        return assets.findById(id).filter(asset -> asset.getArtistId().equals(owned))
                .orElseThrow(() -> new EpkAssetNotFoundException(id));
    }
}
