package com.gresk.modules.artist.application.usecase.roster;

import com.gresk.modules.artist.application.port.in.roster.ListBandMembersUseCase;
import com.gresk.modules.artist.domain.model.roster.BandMember;
import com.gresk.modules.artist.domain.port.out.roster.BandMemberRepository;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListBandMembersService implements ListBandMembersUseCase {

    private final BandMemberRepository bandMemberRepository;

    @Override
    public List<BandMember> execute(String artistId, String promoterId) {
        return bandMemberRepository.findAllByArtistId(ArtistId.of(artistId));
    }
}
