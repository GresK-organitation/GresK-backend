package com.gresk.modules.artist.application.usecase.roster;

import com.gresk.modules.artist.api.ArtistTeamApi;
import com.gresk.modules.artist.api.BandMemberView;
import com.gresk.modules.artist.domain.model.roster.BandMember;
import com.gresk.modules.artist.domain.model.roster.BandMemberId;
import com.gresk.modules.artist.domain.port.out.roster.BandMemberRepository;
import com.gresk.modules.artist.domain.port.out.roster.RosterMemberRepository;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ArtistTeamApiService implements ArtistTeamApi {

    private final BandMemberRepository bandMembers;
    private final RosterMemberRepository rosterMembers;

    @Override
    public List<BandMemberView> findBandMembers(Collection<UUID> bandMemberIds, UUID promoterId) {
        return bandMemberIds.isEmpty() ? List.of()
                : bandMembers.findAllById(bandMemberIds.stream().map(BandMemberId::of).toList()).stream()
                .filter(member -> member.getPromoterId().value().equals(promoterId))
                .map(ArtistTeamApiService::toView).toList();
    }

    @Override
    public boolean isRepresentedBy(UUID artistId, UUID promoterId) {
        return rosterMembers.existsByArtistIdAndPromoterId(ArtistId.of(artistId), PromoterId.of(promoterId));
    }

    private static BandMemberView toView(BandMember member) {
        return new BandMemberView(member.getId().value(), member.getName().value(), member.getRoleInBand(), member.getDocuments());
    }
}
