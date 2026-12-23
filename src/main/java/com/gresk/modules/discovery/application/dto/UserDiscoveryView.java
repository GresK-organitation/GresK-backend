package com.gresk.modules.discovery.application.dto;

import com.gresk.modules.discovery.domain.model.collection.DiscoverySource;
import com.gresk.modules.discovery.domain.model.collection.EarlyStamp;
import com.gresk.modules.discovery.domain.model.profile.SizeTier;

import java.time.Instant;
import java.util.Set;

public record UserDiscoveryView(
        String artistId,
        String artistName,
        SizeTier sizeTierAtDiscovery,
        SizeTier sizeTierNow,
        int levelAtDiscovery,
        Instant discoveredAt,
        Set<DiscoverySource> sources,
        EarlyStamp earlyStamp
) {
}
