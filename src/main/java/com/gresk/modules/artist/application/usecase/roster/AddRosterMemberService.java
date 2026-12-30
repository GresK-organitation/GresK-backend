package com.gresk.modules.artist.application.usecase.roster;

import com.gresk.modules.artist.application.command.roster.AddRosterMemberCommand;
import com.gresk.modules.artist.application.port.in.roster.AddRosterMemberUseCase;
import com.gresk.modules.artist.application.usecase.profile.OwnedArtists;
import com.gresk.modules.artist.domain.model.roster.RosterMember;
import com.gresk.modules.artist.domain.port.out.roster.RosterMemberRepository;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AddRosterMemberService implements AddRosterMemberUseCase {

    private final OwnedArtists artists;
    private final RosterMemberRepository members;

    @Override
    public RosterMember execute(AddRosterMemberCommand command) {
        ArtistId artistId = artists.require(command.artistId(), command.promoterId());
        return members.save(RosterMember.create(artistId, PromoterId.of(command.promoterId()), command.contact().toContact(),
                command.primary()));
    }
}
