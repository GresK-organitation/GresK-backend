package com.gresk.modules.artist.application.usecase.roster;

import com.gresk.modules.artist.application.port.in.roster.DeactivateRosterMemberUseCase;
import com.gresk.modules.artist.domain.model.roster.RosterMember;
import com.gresk.modules.artist.domain.port.out.roster.RosterMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class DeactivateRosterMemberService implements DeactivateRosterMemberUseCase {

    private final OwnedRosterMembers ownedMembers;
    private final RosterMemberRepository members;

    @Override
    public RosterMember execute(UUID artistId, UUID rosterMemberId, UUID promoterId) {
        RosterMember member = ownedMembers.find(artistId, rosterMemberId, promoterId);
        member.deactivate();
        return members.save(member);
    }
}
