package com.gresk.modules.artist.application.port.in.roster;

import com.gresk.modules.artist.application.command.roster.AddBandMemberCommand;
import com.gresk.modules.artist.domain.model.roster.BandMember;

/** Da de alta a un músico de un artista propio. */
public interface AddBandMemberUseCase {

    BandMember execute(AddBandMemberCommand command);
}
