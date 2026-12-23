package com.gresk.modules.artist.application.port.in.roster;

import com.gresk.modules.artist.application.command.roster.UpdateBandMemberDocumentCommand;
import com.gresk.modules.artist.domain.model.roster.BandMember;

public interface UpdateBandMemberDocumentUseCase {
    BandMember execute(UpdateBandMemberDocumentCommand command);
}
