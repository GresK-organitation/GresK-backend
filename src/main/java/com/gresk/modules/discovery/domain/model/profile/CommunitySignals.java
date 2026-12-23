package com.gresk.modules.discovery.domain.model.profile;

public record CommunitySignals(
        long reviewCount,
        long verifiedAttendeesCount,
        long knownByCount
) {
}
