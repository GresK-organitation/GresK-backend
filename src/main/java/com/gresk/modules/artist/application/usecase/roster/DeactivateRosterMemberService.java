package com.gresk.modules.artist.application.usecase.roster;

import com.gresk.modules.artist.application.port.in.roster.DeactivateRosterMemberUseCase;
import com.gresk.modules.artist.domain.exception.roster.RosterMemberNotFoundException;
import com.gresk.modules.artist.domain.model.roster.RosterMember;
import com.gresk.modules.artist.domain.model.roster.RosterMemberId;
import com.gresk.modules.artist.domain.port.out.roster.RosterMemberRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class DeactivateRosterMemberService implements DeactivateRosterMemberUseCase {

    private final RosterMemberRepository rosterMemberRepository;

    @Override
    public RosterMember execute(String rosterMemberId, String promoterId) {
        RosterMember member = rosterMemberRepository
                .findByIdAndPromoterId(RosterMemberId.of(rosterMemberId), PromoterId.of(promoterId))
                .orElseThrow(() -> new RosterMemberNotFoundException(rosterMemberId));
        member.deactivate();
        return rosterMemberRepository.save(member);
    }
}
