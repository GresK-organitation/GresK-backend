package com.gresk.modules.artist.domain.exception.epk;

import com.gresk.shared.domain.exception.NotFoundException;

public class EpkAssetNotFoundException extends NotFoundException {
    public EpkAssetNotFoundException(String epkAssetId) {
        super("EPK_ASSET_NOT_FOUND", "EPK asset not found: " + epkAssetId);
    }
}
