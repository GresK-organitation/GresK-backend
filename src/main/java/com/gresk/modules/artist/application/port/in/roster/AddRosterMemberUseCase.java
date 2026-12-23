package com.gresk.modules.artist.application.port.in.roster;

import com.gresk.modules.artist.application.command.roster.AddRosterMemberCommand;
import com.gresk.modules.artist.domain.model.roster.RosterMember;

public interface AddRosterMemberUseCase {
    RosterMember execute(AddRosterMemberCommand command);
}
