package com.gresk.modules.artist.domain.exception.roster;

import com.gresk.modules.artist.domain.model.roster.RosterMemberId;
import com.gresk.shared.domain.exception.NotFoundException;

public class RosterMemberNotFoundException extends NotFoundException {

    public RosterMemberNotFoundException(RosterMemberId id) {
        super("ROSTER_MEMBER_NOT_FOUND", "Roster member not found: " + id.value());
    }
}
