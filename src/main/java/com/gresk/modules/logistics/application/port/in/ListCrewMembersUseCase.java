package com.gresk.modules.logistics.application.port.in;

import com.gresk.modules.logistics.domain.model.CrewMember;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** El equipo de la promotora, por nombre. */
public interface ListCrewMembersUseCase {

    PageResult<CrewMember> execute(UUID promoterId, boolean activeOnly, PageQuery page);
}
