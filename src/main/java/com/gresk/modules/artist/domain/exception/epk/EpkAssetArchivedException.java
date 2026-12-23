package com.gresk.modules.artist.domain.exception.epk;

import com.gresk.shared.domain.exception.ConflictException;

public class EpkAssetArchivedException extends ConflictException {
    public EpkAssetArchivedException(String epkAssetId) {
        super("EPK_ASSET_ARCHIVED", "Cannot add a new version to an archived EPK asset: " + epkAssetId);
    }
}
