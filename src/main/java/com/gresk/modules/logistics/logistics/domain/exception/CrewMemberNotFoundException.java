package com.gresk.modules.logistics.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class CrewMemberNotFoundException extends NotFoundException {
    public CrewMemberNotFoundException(String crewMemberId) {
        super("CREW_MEMBER_NOT_FOUND", "Crew member not found: " + crewMemberId);
    }
}
