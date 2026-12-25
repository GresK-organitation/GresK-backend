package com.gresk.modules.artist.application.usecase.roster;

import com.gresk.modules.artist.application.port.in.roster.ListRosterMembersUseCase;
import com.gresk.modules.artist.application.usecase.profile.OwnedArtists;
import com.gresk.modules.artist.domain.model.roster.RosterMember;
import com.gresk.modules.artist.domain.port.out.roster.RosterMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListRosterMembersService implements ListRosterMembersUseCase {

    private final OwnedArtists artists;
    private final RosterMemberRepository members;

    @Override
    public List<RosterMember> execute(UUID artistId, UUID promoterId) {
        return members.findByArtistId(artists.require(artistId, promoterId));
    }
}
