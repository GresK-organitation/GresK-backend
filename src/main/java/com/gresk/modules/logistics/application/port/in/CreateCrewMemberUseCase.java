package com.gresk.modules.logistics.application.port.in;

import com.gresk.modules.logistics.domain.model.CrewMember;
import com.gresk.modules.logistics.domain.model.valueobject.CrewProfile;

import java.util.UUID;

public interface CreateCrewMemberUseCase {

    CrewMember execute(UUID promoterId, CrewProfile profile);
}
