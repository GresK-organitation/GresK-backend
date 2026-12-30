package com.gresk.modules.trends.application.port.in;

import com.gresk.modules.trends.domain.model.FeedSource;
import com.gresk.modules.trends.domain.model.FeedSourceId;

import java.util.UUID;

/** Un admin decide sobre un medio. Falla con 404 {@code FEED_SOURCE_NOT_FOUND} si no existe. */
public interface ReviewFeedSourceUseCase {

    /** Desde ahora todo lo que traiga su feed se publica solo. */
    FeedSource approve(FeedSourceId id, UUID adminId);

    /** Deja de leerse; lo ya publicado se queda. Falla con 409 {@code INVALID_FEED_SOURCE_TRANSITION} si ya estaba rechazado. */
    FeedSource reject(FeedSourceId id, UUID adminId);
}
