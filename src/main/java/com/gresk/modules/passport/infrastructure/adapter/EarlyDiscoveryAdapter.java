package com.gresk.modules.passport.infrastructure.adapter;

import com.gresk.modules.passport.domain.port.out.EarlyDiscoveryPort;
import com.gresk.modules.passport.infrastructure.persistence.repository.EarlyDiscoveryQueryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class EarlyDiscoveryAdapter implements EarlyDiscoveryPort {

    private final EarlyDiscoveryQueryRepository queryRepository;

    @Override
    public boolean hasUndergroundDiscoveryBefore(UUID userId, UUID eventId, Instant eventDate) {
        return eventDate != null && queryRepository.existsUndergroundDiscoveryBefore(userId, eventId, eventDate);
    }
}
