package com.gresk.modules.artist.application.port.in.roster;

import com.gresk.modules.artist.domain.model.roster.BandMember;

import java.util.List;
import java.util.UUID;

/** Los músicos de un artista propio, con su documentación. */
public interface ListBandMembersUseCase {

    List<BandMember> execute(UUID artistId, UUID promoterId);
}
