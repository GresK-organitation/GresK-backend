package com.gresk.modules.discovery.infrastructure.persistence.adapter;

import com.gresk.modules.discovery.domain.port.out.DiscoveryAttendancePort;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Cruza los sellos del pasaporte con el cartel de cada concierto en una sola consulta. */
@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DiscoveryAttendancePersistenceAdapter implements DiscoveryAttendancePort {

    private final JdbcClient jdbc;

    @Override
    public Map<ArtistId, Instant> findLastAttendance(UserId userId, Collection<ArtistId> artistIds) {
        if (artistIds.isEmpty()) return Map.of();
        Map<ArtistId, Instant> last = new HashMap<>();
        jdbc.sql("""
                        SELECT ea.artist_id, MAX(ps.event_date) AS last_date
                        FROM passport_stamps ps JOIN event_artists ea ON ea.event_id = ps.event_id
                        WHERE ps.user_id = :userId AND ps.status = 'ACTIVE' AND ps.event_date IS NOT NULL AND ea.artist_id IN (:artistIds)
                        GROUP BY ea.artist_id""")
                .param("userId", userId.value())
                .param("artistIds", artistIds.stream().map(ArtistId::value).toList())
                .query(row -> {
                    last.put(ArtistId.of(row.getObject("artist_id", UUID.class)), row.getTimestamp("last_date").toInstant());
                });
        return last;
    }
}
