package com.gresk.modules.logistics.application.usecase;

import com.gresk.modules.logistics.application.port.in.ListCrewMembersUseCase;
import com.gresk.modules.logistics.domain.model.CrewMember;
import com.gresk.modules.logistics.domain.port.out.CrewMemberRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListCrewMembersService implements ListCrewMembersUseCase {

    private final CrewMemberRepository crew;

    @Override
    public PageResult<CrewMember> execute(UUID promoterId, boolean activeOnly, PageQuery page) {
        return crew.findPage(PromoterId.of(promoterId), activeOnly, page);
    }
}
