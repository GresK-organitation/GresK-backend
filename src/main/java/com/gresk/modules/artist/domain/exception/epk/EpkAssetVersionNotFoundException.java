package com.gresk.modules.artist.domain.exception.epk;

import com.gresk.shared.domain.exception.NotFoundException;

public class EpkAssetVersionNotFoundException extends NotFoundException {
    public EpkAssetVersionNotFoundException(String epkAssetId, int versionNumber) {
        super("EPK_ASSET_VERSION_NOT_FOUND", "Version " + versionNumber + " not found for EPK asset: " + epkAssetId);
    }
}
