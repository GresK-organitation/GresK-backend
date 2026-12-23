package com.gresk.modules.discovery.application.port.in.collection;

import com.gresk.modules.discovery.application.dto.RegisteredDiscovery;
import com.gresk.modules.discovery.domain.model.collection.DiscoverySource;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;

/** Apunta que una persona ha descubierto a un artista; si ya lo tenía, solo suma la acción. */
public interface RegisterDiscoveryUseCase {

    RegisteredDiscovery execute(UserId userId, ArtistId artistId, DiscoverySource source);
}
