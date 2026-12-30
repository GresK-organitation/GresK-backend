package com.gresk.modules.tastemaker.application.usecase;

import com.gresk.modules.artist.api.ArtistTeamApi;
import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.tastemaker.domain.model.Recommendation;
import com.gresk.modules.tastemaker.domain.model.TastemakerProfile;
import com.gresk.modules.tastemaker.domain.model.TastemakerType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Si quien recomienda tiene interés en lo que recomienda. Solo se puede saber de una promotora: si organiza el concierto (dato
 * seguro) o si ha dado de alta al equipo del artista (indicio, no exclusividad). Los recintos no son de nadie en el catálogo, y de
 * sellos, medios y artistas no hay dato: en esos casos la única señal es el patrocinio que declara el propio creador.
 */
@Component
@RequiredArgsConstructor
class ConflictOfInterest {

    private final EventApi events;
    private final ArtistTeamApi teams;

    boolean appliesTo(Recommendation recommendation, TastemakerProfile tastemaker) {
        if (tastemaker.getType() != TastemakerType.PROMOTER) return false;
        UUID promoterId = tastemaker.getAccountId().value();   // una promotora tiene el mismo id que su cuenta
        UUID targetId = recommendation.getTargetId();
        return switch (recommendation.getTargetType()) {
            case EVENT -> events.find(targetId).map(event -> promoterId.equals(event.promoterId())).orElse(false);
            case ARTIST -> teams.isRepresentedBy(targetId, promoterId);
            case VENUE, CURATED_LIST -> false;
        };
    }
}
