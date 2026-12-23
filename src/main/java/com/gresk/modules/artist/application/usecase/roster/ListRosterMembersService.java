package com.gresk.modules.artist.application.usecase.roster;

import com.gresk.modules.artist.application.port.in.roster.ListRosterMembersUseCase;
import com.gresk.modules.artist.domain.model.roster.RosterMember;
import com.gresk.modules.artist.domain.port.out.roster.RosterMemberRepository;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListRosterMembersService implements ListRosterMembersUseCase {

    private final RosterMemberRepository rosterMemberRepository;

    @Override
    public List<RosterMember> execute(String artistId, String promoterId) {
        return rosterMemberRepository.findAllByArtistId(ArtistId.of(artistId));
    }
}
