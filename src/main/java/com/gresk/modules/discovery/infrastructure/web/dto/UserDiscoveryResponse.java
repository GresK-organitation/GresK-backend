package com.gresk.modules.discovery.infrastructure.web.dto;

import com.gresk.modules.discovery.domain.model.collection.DiscoverySource;
import com.gresk.modules.discovery.domain.model.collection.EarlyStamp;
import com.gresk.modules.discovery.domain.model.profile.SizeTier;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** @param levelAtDiscovery de 0 (muy conocido) a 3 (casi nadie lo conoce) */
public record UserDiscoveryResponse(UUID artistId, String artistName, SizeTier sizeTierAtDiscovery, SizeTier sizeTierNow,
                                    int levelAtDiscovery, Instant discoveredAt, List<DiscoverySource> sources, EarlyStamp earlyStamp) {}
