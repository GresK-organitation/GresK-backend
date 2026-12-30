package com.gresk.modules.artist.domain.exception.epk;

import com.gresk.modules.artist.domain.model.epk.EpkAssetId;
import com.gresk.shared.domain.exception.ConflictException;

public class EpkAssetArchivedException extends ConflictException {

    public EpkAssetArchivedException(EpkAssetId id) {
        super("EPK_ASSET_ARCHIVED", "Cannot add a new version to an archived EPK asset: " + id.value());
    }
}
