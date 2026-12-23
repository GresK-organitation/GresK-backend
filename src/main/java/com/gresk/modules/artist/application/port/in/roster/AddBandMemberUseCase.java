package com.gresk.modules.artist.application.port.in.roster;

import com.gresk.modules.artist.application.command.roster.AddBandMemberCommand;
import com.gresk.modules.artist.domain.model.roster.BandMember;

public interface AddBandMemberUseCase {
    BandMember execute(AddBandMemberCommand command);
}
