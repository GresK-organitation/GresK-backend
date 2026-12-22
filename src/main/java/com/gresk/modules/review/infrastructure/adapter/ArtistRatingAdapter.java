package com.gresk.modules.review.infrastructure.adapter;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.review.domain.port.out.ArtistRatingPort;
import com.gresk.modules.review.infrastructure.persistence.ArtistRatingQueryRepository;
import com.gresk.shared.domain.id.EventId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Actualiza el avgRating del Artist vinculado al evento tras una review.
 * Sólo usa artist_rating de todas las reviews de los eventos de ese artista.
 */
@Component("reviewArtistRatingAdapter")
@RequiredArgsConstructor
public class ArtistRatingAdapter implements ArtistRatingPort {

    private final EventApi events;
    private final ArtistApi                  artists;
    private final ArtistRatingQueryRepository artistRatingQueryRepository;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void recalculateForEvent(EventId eventId) {
        // Siempre en el mismo orden: dos carteles con los mismos artistas no se bloquean entre sí.
        events.get(eventId.value()).artistIds().stream().sorted().forEach(artistId -> artists.updateRating(artistId, () -> {
            Double average = artistRatingQueryRepository.getAvgArtistRatingByArtistId(artistId);
            return average != null ? average : 0;
        }));
    }
}
