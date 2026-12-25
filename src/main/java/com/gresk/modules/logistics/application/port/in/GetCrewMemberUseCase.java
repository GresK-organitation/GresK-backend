package com.gresk.modules.logistics.application.port.in;

import com.gresk.modules.logistics.domain.model.CrewMember;

import java.util.UUID;

public interface GetCrewMemberUseCase {

    CrewMember execute(UUID crewMemberId, UUID promoterId);
}
