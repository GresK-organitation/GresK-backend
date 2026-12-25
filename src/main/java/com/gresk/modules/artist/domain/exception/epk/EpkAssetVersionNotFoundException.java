package com.gresk.modules.artist.domain.exception.epk;

import com.gresk.modules.artist.domain.model.epk.EpkAssetId;
import com.gresk.shared.domain.exception.NotFoundException;

public class EpkAssetVersionNotFoundException extends NotFoundException {

    public EpkAssetVersionNotFoundException(EpkAssetId id, int versionNumber) {
        super("EPK_ASSET_VERSION_NOT_FOUND", "Version " + versionNumber + " not found for EPK asset: " + id.value());
    }
}
