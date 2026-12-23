package com.gresk.modules.tastemaker.infrastructure.adapter;

import com.gresk.modules.artist.api.ArtistTeamApi;
import com.gresk.modules.tastemaker.domain.port.out.RosterAffiliationPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Aproxima un vínculo de representación entre una promotora y un artista a partir del equipo que la promotora ha dado de alta.
 * Es una heurística débil: ver {@link RosterAffiliationPort}.
 */
@Component
@RequiredArgsConstructor
public class RosterAffiliationAdapter implements RosterAffiliationPort {

    private final ArtistTeamApi teams;

    @Override
    public boolean isArtistRosteredToPromoter(UUID artistId, UUID promoterId) {
        return teams.isRepresentedBy(artistId, promoterId);
    }
}
