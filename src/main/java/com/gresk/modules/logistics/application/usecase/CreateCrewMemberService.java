package com.gresk.modules.logistics.application.usecase;

import com.gresk.modules.logistics.application.port.in.CreateCrewMemberUseCase;
import com.gresk.modules.logistics.domain.model.CrewMember;
import com.gresk.modules.logistics.domain.model.valueobject.CrewProfile;
import com.gresk.modules.logistics.domain.port.out.CrewMemberRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CreateCrewMemberService implements CreateCrewMemberUseCase {

    private final CrewMemberRepository crew;

    @Override
    public CrewMember execute(UUID promoterId, CrewProfile profile) {
        return crew.save(CrewMember.create(PromoterId.of(promoterId), profile));
    }
}
