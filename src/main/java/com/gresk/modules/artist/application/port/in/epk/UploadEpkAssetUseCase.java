package com.gresk.modules.artist.application.port.in.epk;

import com.gresk.modules.artist.application.command.epk.UploadEpkAssetCommand;
import com.gresk.modules.artist.domain.model.epk.EpkAsset;

public interface UploadEpkAssetUseCase {
    EpkAsset execute(UploadEpkAssetCommand command);
}
