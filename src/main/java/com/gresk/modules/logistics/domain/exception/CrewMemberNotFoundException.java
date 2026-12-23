package com.gresk.modules.logistics.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

import java.util.UUID;

/** La persona del equipo no existe o es de otra promotora. */
public class CrewMemberNotFoundException extends NotFoundException {

    public CrewMemberNotFoundException(UUID crewMemberId) {
        super("CREW_MEMBER_NOT_FOUND", "Crew member not found: " + crewMemberId);
    }
}
