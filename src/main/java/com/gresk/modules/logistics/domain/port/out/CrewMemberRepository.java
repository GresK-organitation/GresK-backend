package com.gresk.modules.logistics.domain.port.out;

import com.gresk.modules.logistics.domain.model.CrewMember;
import com.gresk.modules.logistics.domain.model.CrewMemberId;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CrewMemberRepository {

    CrewMember save(CrewMember crewMember);

    Optional<CrewMember> findById(CrewMemberId id, PromoterId promoterId);

    /** Los que sean de la promotora, sin un orden concreto. */
    List<CrewMember> findAllById(Collection<CrewMemberId> ids, PromoterId promoterId);

    /** Por nombre. */
    PageResult<CrewMember> findPage(PromoterId promoterId, boolean activeOnly, PageQuery page);
}
