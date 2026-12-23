package com.gresk.modules.artist.domain.port.out.roster;

import com.gresk.modules.artist.domain.model.roster.RosterMember;
import com.gresk.modules.artist.domain.model.roster.RosterMemberId;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;

import java.util.List;
import java.util.Optional;

public interface RosterMemberRepository {
    RosterMember save(RosterMember member);
    Optional<RosterMember> findById(RosterMemberId id);
    Optional<RosterMember> findByIdAndPromoterId(RosterMemberId id, PromoterId promoterId);
    List<RosterMember> findAllByArtistId(ArtistId artistId);
    void deleteById(RosterMemberId id);
    boolean existsByArtistIdAndPromoterId(ArtistId artistId, PromoterId promoterId);
}
