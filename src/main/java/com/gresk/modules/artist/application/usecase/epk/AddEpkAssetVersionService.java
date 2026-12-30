package com.gresk.modules.artist.application.usecase.epk;

import com.gresk.modules.artist.application.command.epk.AddEpkAssetVersionCommand;
import com.gresk.modules.artist.application.port.in.epk.AddEpkAssetVersionUseCase;
import com.gresk.modules.artist.domain.model.epk.EpkAsset;
import com.gresk.modules.artist.domain.port.out.epk.EpkAssetRepository;
import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.port.out.RawFileStoragePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionOperations;

/** Comprueba antes de subir que el material admite versiones, y vuelve a comprobarlo al guardar. */
@Service
@RequiredArgsConstructor
public class AddEpkAssetVersionService implements AddEpkAssetVersionUseCase {

    private final OwnedEpkAssets ownedAssets;
    private final EpkAssetRepository assets;
    private final RawFileStoragePort storage;
    private final TransactionOperations transaction;

    @Override
    public EpkAsset execute(AddEpkAssetVersionCommand command) {
        EpkAsset current = find(command);
        current.requireNotArchived();
        FileUpload file = command.file();
        return storage.uploadThen(file, EpkFolders.of(current.getArtistId()), stored -> transaction.execute(status -> {
            EpkAsset asset = find(command);
            asset.addVersion(stored, file.filename(), file.contentType(), file.size(), command.promoterId().toString());
            return assets.save(asset);
        }));
    }

    private EpkAsset find(AddEpkAssetVersionCommand command) {
        return ownedAssets.find(command.artistId(), command.epkAssetId(), command.promoterId());
    }
}
