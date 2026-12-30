package com.gresk.modules.logistics.application.usecase;

import com.gresk.modules.logistics.application.port.in.DeactivateCrewMemberUseCase;
import com.gresk.modules.logistics.domain.model.CrewMember;
import com.gresk.modules.logistics.domain.port.out.CrewMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class DeactivateCrewMemberService implements DeactivateCrewMemberUseCase {

    private final LogisticsLookups lookups;
    private final CrewMemberRepository crew;

    @Override
    public CrewMember execute(UUID crewMemberId, UUID promoterId) {
        CrewMember crewMember = lookups.crewMember(crewMemberId, promoterId);
        crewMember.deactivate();
        return crew.save(crewMember);
    }
}
