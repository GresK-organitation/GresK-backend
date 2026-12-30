package com.gresk.modules.artist.domain.port.out.roster;

import com.gresk.modules.artist.domain.model.roster.BandMember;
import com.gresk.modules.artist.domain.model.roster.BandMemberId;
import com.gresk.shared.domain.id.ArtistId;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/** Los músicos de cada artista, con su documentación. */
public interface BandMemberRepository {

    BandMember save(BandMember member);

    Optional<BandMember> findById(BandMemberId id);

    /** Los que existan de esos, sin un orden concreto. */
    List<BandMember> findAllById(Collection<BandMemberId> ids);

    /** Del más antiguo al más reciente. */
    List<BandMember> findByArtistId(ArtistId artistId);

    /** Músicos en activo con algún documento que caduca como tarde ese día. Solo los ids, para tratarlos de uno en uno. */
    List<BandMemberId> findIdsWithDocumentsExpiringBy(LocalDate day);
}
