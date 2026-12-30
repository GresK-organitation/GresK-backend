package com.gresk.modules.logistics.application.port.in;

import com.gresk.modules.logistics.domain.model.CrewMember;
import com.gresk.modules.logistics.domain.model.valueobject.CrewProfile;
import com.gresk.shared.domain.valueobject.IdentityDocument;

import java.util.List;
import java.util.UUID;

public interface UpdateCrewMemberUseCase {

    /** @param documents sustituyen a los de su mismo tipo; los demás se conservan */
    CrewMember execute(UUID crewMemberId, UUID promoterId, CrewProfile profile, List<IdentityDocument> documents);
}
