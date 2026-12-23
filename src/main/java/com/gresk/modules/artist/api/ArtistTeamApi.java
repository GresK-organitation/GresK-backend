package com.gresk.modules.artist.api;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

/** Las personas de un artista: músicos y equipo de representación. */
public interface ArtistTeamApi {

    /** Los que haya dado de alta la promotora de esos, con su documentación. Contiene datos personales. */
    List<BandMemberView> findBandMembers(Collection<UUID> bandMemberIds, UUID promoterId);

    /** Si la promotora tiene a alguien en el equipo de representación del artista. */
    boolean isRepresentedBy(UUID artistId, UUID promoterId);
}
