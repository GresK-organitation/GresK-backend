package com.gresk.modules.artist.domain.port.out.roster;

import com.gresk.modules.artist.domain.model.roster.BandMember;
import com.gresk.modules.artist.domain.model.roster.BandMemberId;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface BandMemberRepository {
    BandMember save(BandMember member);
    Optional<BandMember> findById(BandMemberId id);
    Optional<BandMember> findByIdAndPromoterId(BandMemberId id, PromoterId promoterId);
    /** Los que existan de esos, sin un orden concreto. */
    List<BandMember> findAllById(Collection<BandMemberId> ids);

    List<BandMember> findAllByArtistId(ArtistId artistId);
    /** Usado por el scheduler diario para evaluar caducidades sin cargar toda la promotora artista a artista. */
    List<BandMember> findAllActiveWithDocuments();
    void deleteById(BandMemberId id);
}
