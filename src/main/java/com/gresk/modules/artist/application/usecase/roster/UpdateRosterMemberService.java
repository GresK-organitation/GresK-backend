package com.gresk.modules.artist.application.usecase.roster;

import com.gresk.modules.artist.application.command.roster.UpdateRosterMemberCommand;
import com.gresk.modules.artist.application.port.in.roster.UpdateRosterMemberUseCase;
import com.gresk.modules.artist.domain.model.roster.RosterMember;
import com.gresk.modules.artist.domain.port.out.roster.RosterMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdateRosterMemberService implements UpdateRosterMemberUseCase {

    private final OwnedRosterMembers ownedMembers;
    private final RosterMemberRepository members;

    @Override
    public RosterMember execute(UpdateRosterMemberCommand command) {
        RosterMember member = ownedMembers.find(command.artistId(), command.rosterMemberId(), command.promoterId());
        member.update(command.contact().toContact(), command.primary(), command.active());
        return members.save(member);
    }
}
