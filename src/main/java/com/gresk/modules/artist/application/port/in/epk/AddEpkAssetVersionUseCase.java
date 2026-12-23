package com.gresk.modules.artist.application.port.in.epk;

import com.gresk.modules.artist.application.command.epk.AddEpkAssetVersionCommand;
import com.gresk.modules.artist.domain.model.epk.EpkAsset;

public interface AddEpkAssetVersionUseCase {
    EpkAsset execute(AddEpkAssetVersionCommand command);
}
