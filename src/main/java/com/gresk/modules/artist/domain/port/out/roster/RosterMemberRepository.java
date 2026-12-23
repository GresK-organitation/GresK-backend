package com.gresk.modules.artist.domain.port.out.roster;

import com.gresk.modules.artist.domain.model.roster.RosterMember;
import com.gresk.modules.artist.domain.model.roster.RosterMemberId;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;

import java.util.List;
import java.util.Optional;

/** El equipo de representación de cada artista. */
public interface RosterMemberRepository {

    RosterMember save(RosterMember member);

    Optional<RosterMember> findById(RosterMemberId id);

    /** Del más antiguo al más reciente, también los inactivos. */
    List<RosterMember> findByArtistId(ArtistId artistId);

    boolean existsByArtistIdAndPromoterId(ArtistId artistId, PromoterId promoterId);
}
