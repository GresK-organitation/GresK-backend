package com.gresk.modules.discovery.application.port.in.collection;

import com.gresk.modules.discovery.domain.model.collection.DiscoverySource;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;

/** Quita una acción, como «Guardar», de un descubrimiento, que se conserva. */
public interface RemoveDiscoverySourceUseCase {

    void execute(UserId userId, ArtistId artistId, DiscoverySource source);
}
