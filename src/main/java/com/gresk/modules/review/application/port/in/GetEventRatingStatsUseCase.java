package com.gresk.modules.review.application.port.in;

import com.gresk.modules.event.api.EventView;

import java.util.UUID;

/** Las medias de un evento, solo con reseñas de quien entró de verdad. */
public interface GetEventRatingStatsUseCase {

    EventView.Ratings execute(UUID eventId);
}
