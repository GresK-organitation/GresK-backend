package com.gresk.modules.artist.application.usecase.epk;

import com.gresk.modules.artist.application.command.epk.UploadEpkAssetCommand;
import com.gresk.modules.artist.application.port.in.epk.UploadEpkAssetUseCase;
import com.gresk.modules.artist.domain.model.epk.EpkAsset;
import com.gresk.modules.artist.domain.model.epk.EpkAssetType;
import com.gresk.modules.artist.domain.port.out.epk.EpkAssetRepository;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.port.out.RawFileStoragePort;
import com.gresk.shared.domain.valueobject.AssetId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UploadEpkAssetService implements UploadEpkAssetUseCase {

    private final RawFileStoragePort     rawFileStorage;
    private final EpkAssetRepository epkAssetRepository;

    @Override
    public EpkAsset execute(UploadEpkAssetCommand command) {
        ArtistId artistId = ArtistId.of(command.artistId());
        AssetId storedFile = rawFileStorage.upload(command.file(), "artists/epk/" + artistId.value());

        EpkAsset asset = EpkAsset.create(
                artistId,
                PromoterId.of(command.promoterId()),
                EpkAssetType.valueOf(command.type()),
                command.label(),
                storedFile,
                command.file().filename(),
                command.file().contentType(),
                command.file().size(),
                command.uploadedByUserId()
        );
        return epkAssetRepository.save(asset);
    }
}
