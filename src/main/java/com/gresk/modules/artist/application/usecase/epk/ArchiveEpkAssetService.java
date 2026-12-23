package com.gresk.modules.artist.application.usecase.epk;

import com.gresk.modules.artist.application.port.in.epk.ArchiveEpkAssetUseCase;
import com.gresk.modules.artist.domain.exception.epk.EpkAssetNotFoundException;
import com.gresk.modules.artist.domain.model.epk.EpkAsset;
import com.gresk.modules.artist.domain.model.epk.EpkAssetId;
import com.gresk.modules.artist.domain.port.out.epk.EpkAssetRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ArchiveEpkAssetService implements ArchiveEpkAssetUseCase {

    private final EpkAssetRepository epkAssetRepository;

    @Override
    public void execute(String epkAssetId, String promoterId) {
        EpkAsset asset = epkAssetRepository.findByIdAndPromoterId(
                        EpkAssetId.of(epkAssetId), PromoterId.of(promoterId))
                .orElseThrow(() -> new EpkAssetNotFoundException(epkAssetId));
        asset.archive();
        epkAssetRepository.save(asset);
    }
}
