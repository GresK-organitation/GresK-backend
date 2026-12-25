package com.gresk.modules.trends.application.port.in;

import com.gresk.modules.trends.application.command.RegisterFeedSourceCommand;
import com.gresk.modules.trends.domain.model.FeedSource;

/** Un admin añade un medio, que no se lee hasta que se aprueba. Falla con 409 {@code DUPLICATE_FEED_SOURCE} si su feed ya está. */
public interface RegisterFeedSourceUseCase {

    FeedSource execute(RegisterFeedSourceCommand command);
}
