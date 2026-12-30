package com.gresk.modules.artist.application.usecase.roster;

import com.gresk.modules.artist.application.usecase.profile.OwnedArtists;
import com.gresk.modules.artist.domain.exception.roster.RosterMemberNotFoundException;
import com.gresk.modules.artist.domain.model.roster.RosterMember;
import com.gresk.modules.artist.domain.model.roster.RosterMemberId;
import com.gresk.modules.artist.domain.port.out.roster.RosterMemberRepository;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** El equipo de los artistas de la promotora que hace la petición. */
@Component
@RequiredArgsConstructor
class OwnedRosterMembers {

    private final OwnedArtists artists;
    private final RosterMemberRepository members;

    RosterMember find(UUID artistId, UUID rosterMemberId, UUID promoterId) {
        ArtistId owned = artists.require(artistId, promoterId);
        RosterMemberId id = RosterMemberId.of(rosterMemberId);
        return members.findById(id).filter(member -> member.getArtistId().equals(owned))
                .orElseThrow(() -> new RosterMemberNotFoundException(id));
    }
}
