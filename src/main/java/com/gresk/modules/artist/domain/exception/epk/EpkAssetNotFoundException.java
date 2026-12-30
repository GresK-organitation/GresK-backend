package com.gresk.modules.artist.domain.exception.epk;

import com.gresk.modules.artist.domain.model.epk.EpkAssetId;
import com.gresk.shared.domain.exception.NotFoundException;

public class EpkAssetNotFoundException extends NotFoundException {

    public EpkAssetNotFoundException(EpkAssetId id) {
        super("EPK_ASSET_NOT_FOUND", "EPK asset not found: " + id.value());
    }
}
