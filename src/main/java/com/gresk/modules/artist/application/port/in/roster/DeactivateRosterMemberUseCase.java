package com.gresk.modules.artist.application.port.in.roster;

import com.gresk.modules.artist.domain.model.roster.RosterMember;

public interface DeactivateRosterMemberUseCase {
    RosterMember execute(String rosterMemberId, String promoterId);
}
