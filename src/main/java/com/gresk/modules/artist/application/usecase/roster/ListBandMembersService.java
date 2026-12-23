package com.gresk.modules.artist.application.usecase.roster;

import com.gresk.modules.artist.application.port.in.roster.ListBandMembersUseCase;
import com.gresk.modules.artist.application.usecase.profile.OwnedArtists;
import com.gresk.modules.artist.domain.model.roster.BandMember;
import com.gresk.modules.artist.domain.port.out.roster.BandMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListBandMembersService implements ListBandMembersUseCase {

    private final OwnedArtists artists;
    private final BandMemberRepository members;

    @Override
    public List<BandMember> execute(UUID artistId, UUID promoterId) {
        return members.findByArtistId(artists.require(artistId, promoterId));
    }
}
