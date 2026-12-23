package com.gresk.modules.logistics.application.usecase;

import com.gresk.modules.logistics.application.port.in.GetCrewMemberUseCase;
import com.gresk.modules.logistics.domain.model.CrewMember;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetCrewMemberService implements GetCrewMemberUseCase {

    private final LogisticsLookups lookups;

    @Override
    public CrewMember execute(UUID crewMemberId, UUID promoterId) {
        return lookups.crewMember(crewMemberId, promoterId);
    }
}
