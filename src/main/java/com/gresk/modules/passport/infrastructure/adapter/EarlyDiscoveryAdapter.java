package com.gresk.modules.passport.infrastructure.adapter;

import com.gresk.modules.passport.domain.port.out.EarlyDiscoveryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

/** Lee con SQL los descubrimientos ({@code discovery}) y los carteles ({@code event}). */
@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EarlyDiscoveryAdapter implements EarlyDiscoveryPort {

    private final JdbcClient jdbc;

    @Override
    public boolean hasUndergroundDiscoveryBefore(UUID userId, UUID eventId, Instant date) {
        return jdbc.sql("""
                        SELECT EXISTS (
                            SELECT 1 FROM user_artist_discovery d JOIN event_artists ea ON ea.artist_id = d.artist_id
                            WHERE d.user_id = :user AND ea.event_id = :event AND d.discovered_at < :date
                              AND d.size_tier_at_discovery IN ('SMALL', 'MICRO', 'NO_SPOTIFY'))""")
                .param("user", userId).param("event", eventId).param("date", Timestamp.from(date)).query(Boolean.class).single();
    }
}
