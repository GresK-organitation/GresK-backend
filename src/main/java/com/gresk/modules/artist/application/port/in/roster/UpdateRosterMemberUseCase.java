package com.gresk.modules.artist.application.port.in.roster;

import com.gresk.modules.artist.application.command.roster.UpdateRosterMemberCommand;
import com.gresk.modules.artist.domain.model.roster.RosterMember;

public interface UpdateRosterMemberUseCase {
    RosterMember execute(UpdateRosterMemberCommand command);
}
