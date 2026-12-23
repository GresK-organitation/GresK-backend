package com.gresk.modules.discovery.application.dto;

import com.gresk.modules.discovery.domain.model.collection.EarlyStamp;
import com.gresk.modules.discovery.domain.model.collection.UserArtistDiscovery;
import com.gresk.modules.discovery.domain.model.profile.SizeTier;

/**
 * Un artista descubierto, con lo que ha pasado desde entonces.
 *
 * @param artistName {@code null} si el artista ya no existe
 */
public record UserDiscoveryView(UserArtistDiscovery discovery, String artistName, SizeTier sizeTierNow, EarlyStamp earlyStamp) {}
