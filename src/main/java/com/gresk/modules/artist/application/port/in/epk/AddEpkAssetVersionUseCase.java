package com.gresk.modules.artist.application.port.in.epk;

import com.gresk.modules.artist.application.command.epk.AddEpkAssetVersionCommand;
import com.gresk.modules.artist.domain.model.epk.EpkAsset;

/** Sube otra versión de un material. Las anteriores se conservan, y sus enlaces siguen funcionando. */
public interface AddEpkAssetVersionUseCase {

    EpkAsset execute(AddEpkAssetVersionCommand command);
}
