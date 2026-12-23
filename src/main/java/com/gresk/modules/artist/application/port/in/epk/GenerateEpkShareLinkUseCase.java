package com.gresk.modules.artist.application.port.in.epk;

import com.gresk.modules.artist.application.command.epk.GenerateEpkShareLinkCommand;
import com.gresk.modules.artist.domain.model.epk.EpkShareLink;

public interface GenerateEpkShareLinkUseCase {
    EpkShareLink execute(GenerateEpkShareLinkCommand command);
}
