package com.gresk.modules.logistics.application.usecase;

import com.gresk.modules.logistics.application.port.in.UpdateCrewMemberUseCase;
import com.gresk.modules.logistics.domain.model.CrewMember;
import com.gresk.modules.logistics.domain.model.valueobject.CrewProfile;
import com.gresk.modules.logistics.domain.port.out.CrewMemberRepository;
import com.gresk.shared.domain.valueobject.IdentityDocument;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdateCrewMemberService implements UpdateCrewMemberUseCase {

    private final LogisticsLookups lookups;
    private final CrewMemberRepository crew;

    @Override
    public CrewMember execute(UUID crewMemberId, UUID promoterId, CrewProfile profile, List<IdentityDocument> documents) {
        CrewMember crewMember = lookups.crewMember(crewMemberId, promoterId);
        crewMember.update(profile, documents);
        return crew.save(crewMember);
    }
}
