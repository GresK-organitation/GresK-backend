package com.gresk.modules.artist.application.usecase.epk;

import com.gresk.modules.artist.application.command.epk.AddEpkAssetVersionCommand;
import com.gresk.modules.artist.application.port.in.epk.AddEpkAssetVersionUseCase;
import com.gresk.modules.artist.domain.exception.epk.EpkAssetNotFoundException;
import com.gresk.modules.artist.domain.model.epk.EpkAsset;
import com.gresk.modules.artist.domain.model.epk.EpkAssetId;
import com.gresk.modules.artist.domain.port.out.epk.EpkAssetRepository;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.port.out.RawFileStoragePort;
import com.gresk.shared.domain.valueobject.AssetId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AddEpkAssetVersionService implements AddEpkAssetVersionUseCase {

    private final EpkAssetRepository epkAssetRepository;
    private final RawFileStoragePort     rawFileStorage;

    @Override
    public EpkAsset execute(AddEpkAssetVersionCommand command) {
        PromoterId promoterId = PromoterId.of(command.promoterId());
        EpkAssetId epkAssetId = EpkAssetId.of(command.epkAssetId());

        EpkAsset asset = epkAssetRepository.findByIdAndPromoterId(epkAssetId, promoterId)
                .orElseThrow(() -> new EpkAssetNotFoundException(command.epkAssetId()));

        AssetId storedFile = rawFileStorage.upload(command.file(), "artists/epk/" + asset.getArtistId().value());
        asset.addVersion(storedFile, command.file().filename(),
                command.file().contentType(), command.file().size(), command.uploadedByUserId());

        return epkAssetRepository.save(asset);
    }
}
