package com.gresk.modules.review.application.usecase;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.review.domain.port.out.ReviewRatingsQueryPort;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.EventId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Mantiene al día la nota media de los artistas que tocaban en un evento. */
@Component
@RequiredArgsConstructor
class ArtistRatings {

    private final EventApi events;
    private final ArtistApi artists;
    private final ReviewRatingsQueryPort ratings;

    /** Va en la transacción que guarda la reseña, y después de guardarla. */
    void recalculateFor(EventId eventId) {
        // Siempre en el mismo orden: dos carteles con los mismos artistas no se bloquean entre sí.
        events.get(eventId.value()).artistIds().stream().sorted()
                .forEach(id -> artists.updateRating(id, () -> ratings.averageArtistRating(ArtistId.of(id))));
    }
}
