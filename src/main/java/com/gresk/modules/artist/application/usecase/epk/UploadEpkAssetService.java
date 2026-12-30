package com.gresk.modules.artist.application.usecase.epk;

import com.gresk.modules.artist.application.command.epk.UploadEpkAssetCommand;
import com.gresk.modules.artist.application.port.in.epk.UploadEpkAssetUseCase;
import com.gresk.modules.artist.application.usecase.profile.OwnedArtists;
import com.gresk.modules.artist.domain.model.epk.EpkAsset;
import com.gresk.modules.artist.domain.port.out.epk.EpkAssetRepository;
import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.port.out.RawFileStoragePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Sin transacción mientras se sube el fichero. */
@Service
@RequiredArgsConstructor
public class UploadEpkAssetService implements UploadEpkAssetUseCase {

    private final OwnedArtists artists;
    private final EpkAssetRepository assets;
    private final RawFileStoragePort storage;

    @Override
    public EpkAsset execute(UploadEpkAssetCommand command) {
        ArtistId artistId = artists.require(command.artistId(), command.promoterId());
        FileUpload file = command.file();
        return storage.uploadThen(file, EpkFolders.of(artistId), stored -> assets.save(EpkAsset.create(artistId,
                PromoterId.of(command.promoterId()), command.type(), command.label(), stored, file.filename(), file.contentType(),
                file.size(), command.promoterId().toString())));
    }
}
