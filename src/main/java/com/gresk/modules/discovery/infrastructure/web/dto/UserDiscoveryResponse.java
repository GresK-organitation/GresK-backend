package com.gresk.modules.discovery.infrastructure.web.dto;

import com.gresk.modules.discovery.application.dto.UserDiscoveryView;

import java.time.Instant;
import java.util.List;

public record UserDiscoveryResponse(
        String artistId,
        String artistName,
        String sizeTierAtDiscovery,
        String sizeTierNow,
        int levelAtDiscovery,
        Instant discoveredAt,
        List<String> sources,
        String earlyStamp
) {
    public static UserDiscoveryResponse from(UserDiscoveryView v) {
        return new UserDiscoveryResponse(v.artistId(), v.artistName(), v.sizeTierAtDiscovery().name(),
                v.sizeTierNow().name(), v.levelAtDiscovery(), v.discoveredAt(),
                v.sources().stream().map(Enum::name).sorted().toList(), v.earlyStamp().name());
    }
}
