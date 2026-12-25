package com.gresk.modules.artist.application.usecase.epk;

import com.gresk.modules.artist.application.port.in.epk.ArchiveEpkAssetUseCase;
import com.gresk.modules.artist.domain.model.epk.EpkAsset;
import com.gresk.modules.artist.domain.port.out.epk.EpkAssetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ArchiveEpkAssetService implements ArchiveEpkAssetUseCase {

    private final OwnedEpkAssets ownedAssets;
    private final EpkAssetRepository assets;

    @Override
    public void execute(UUID artistId, UUID epkAssetId, UUID promoterId) {
        EpkAsset asset = ownedAssets.find(artistId, epkAssetId, promoterId);
        asset.archive();
        assets.save(asset);
    }
}
