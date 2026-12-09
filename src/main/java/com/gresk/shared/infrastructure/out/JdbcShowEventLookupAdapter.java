package com.gresk.shared.infrastructure.out;

import com.gresk.shared.domain.port.out.ShowEventLookupPort;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/** Lecturas directas a {@code shows} y {@code events} (mismo patrón que los demás adaptadores de consulta entre módulos). */
@Component
@RequiredArgsConstructor
public class JdbcShowEventLookupAdapter implements ShowEventLookupPort {

    private final JdbcTemplate jdbc;

    @Override
    public Optional<ShowRef> findShow(UUID showId, UUID promoterId) {
        return jdbc.query(
                "SELECT id, name, linked_marketplace_event_id FROM shows WHERE id = ? AND promoter_id = ?",
                (rs, n) -> new ShowRef(rs.getObject("id", UUID.class), rs.getString("name"),
                        rs.getObject("linked_marketplace_event_id", UUID.class)),
                showId, promoterId).stream().findFirst();
    }

    @Override
    public Optional<ShowRef> findShowByEvent(UUID eventId, UUID promoterId) {
        return jdbc.query(
                "SELECT id, name, linked_marketplace_event_id FROM shows WHERE linked_marketplace_event_id = ? AND promoter_id = ?",
                (rs, n) -> new ShowRef(rs.getObject("id", UUID.class), rs.getString("name"),
                        rs.getObject("linked_marketplace_event_id", UUID.class)),
                eventId, promoterId).stream().findFirst();
    }

    @Override
    public boolean eventBelongsTo(UUID eventId, UUID promoterId) {
        Integer n = jdbc.queryForObject(
                "SELECT COUNT(*) FROM events WHERE id = ? AND promoter_id = ?", Integer.class, eventId, promoterId);
        return n != null && n > 0;
    }
}
