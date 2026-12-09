package com.gresk.modules.tastemaker.infrastructure.adapter;

import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.artist.domain.port.out.RosterMemberRepositoryPort;
import com.gresk.modules.tastemaker.domain.port.out.RosterAffiliationPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Consulta el módulo artist para aproximar un vínculo de representación
 * entre un promotor y un artista, vía RosterMember. Vive en tastemaker (el
 * consumidor), no en artist, para evitar dependencias inversas.
 * <p>
 * Heurística DÉBIL — ver el javadoc de {@link RosterAffiliationPort}.
 */
@Component
@RequiredArgsConstructor
public class RosterAffiliationAdapter implements RosterAffiliationPort {

    private final RosterMemberRepositoryPort rosterMemberRepositoryPort;

    @Override
    public boolean isArtistRosteredToPromoter(UUID artistId, UUID promoterId) {
        return rosterMemberRepositoryPort.findAllByArtistId(ArtistId.of(artistId)).stream()
                .anyMatch(member -> member.getPromoterId().value().equals(promoterId));
    }
}
