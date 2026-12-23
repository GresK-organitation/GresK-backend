package com.gresk.modules.logistics.application.port.in;

import com.gresk.modules.logistics.domain.model.CrewMember;

import java.util.UUID;

/** La da de baja del equipo. Sigue en las giras en las que estaba. */
public interface DeactivateCrewMemberUseCase {

    CrewMember execute(UUID crewMemberId, UUID promoterId);
}
