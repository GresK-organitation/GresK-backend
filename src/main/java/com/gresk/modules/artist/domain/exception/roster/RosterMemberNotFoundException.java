package com.gresk.modules.artist.domain.exception.roster;

import com.gresk.shared.domain.exception.NotFoundException;

public class RosterMemberNotFoundException extends NotFoundException {
    public RosterMemberNotFoundException(String rosterMemberId) {
        super("ROSTER_MEMBER_NOT_FOUND", "Roster member not found: " + rosterMemberId);
    }
}
