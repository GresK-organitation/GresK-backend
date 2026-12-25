package com.gresk.modules.artist.application.usecase.epk;

import com.gresk.modules.artist.application.port.in.epk.ListEpkAssetsUseCase;
import com.gresk.modules.artist.application.usecase.profile.OwnedArtists;
import com.gresk.modules.artist.domain.model.epk.EpkAsset;
import com.gresk.modules.artist.domain.port.out.epk.EpkAssetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListEpkAssetsService implements ListEpkAssetsUseCase {

    private final OwnedArtists artists;
    private final EpkAssetRepository assets;

    @Override
    public List<EpkAsset> execute(UUID artistId, UUID promoterId) {
        return assets.findByArtistId(artists.require(artistId, promoterId));
    }
}
