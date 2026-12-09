package com.gresk.modules.overview.infrastructure.persistence;

import com.gresk.modules.overview.domain.port.out.OverviewQueryPort;
import com.gresk.modules.overview.domain.service.ShowSuggestionScorer;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.*;

/** Implementación JDBC de solo lectura (mismo patrón que los demás adaptadores de consulta entre módulos). */
@Component
@RequiredArgsConstructor
public class JdbcOverviewQueryAdapter implements OverviewQueryPort {

    private final JdbcTemplate jdbc;

    private static Instant ts(ResultSet rs, String col) throws SQLException {
        var t = rs.getTimestamp(col);
        return t == null ? null : t.toInstant();
    }

    private static UUID uuid(ResultSet rs, String col) throws SQLException {
        return rs.getObject(col, UUID.class);
    }

    private static final RowMapper<EmailRow> EMAIL_ROW = (rs, n) -> new EmailRow(
            uuid(rs, "id"), rs.getString("subject"), rs.getString("from_name"), rs.getString("from_address"),
            rs.getString("classification"), rs.getString("processing_status"), ts(rs, "received_at"));

    private static final RowMapper<ContractRow> CONTRACT_ROW = (rs, n) -> new ContractRow(
            uuid(rs, "id"), rs.getString("reference_number"), rs.getString("type"), rs.getString("status"),
            rs.getString("party_b_name"), rs.getBigDecimal("fee_amount"), rs.getString("fee_currency"));

    @Override
    public Optional<ShowRow> findShow(UUID showId, UUID promoterId) {
        return jdbc.query("""
                SELECT id, name, status, scheduled_date, venue_name, confirmed_capacity, venue_id,
                       linked_marketplace_event_id
                  FROM shows WHERE id = ? AND promoter_id = ?""",
                (rs, n) -> new ShowRow(uuid(rs, "id"), rs.getString("name"), rs.getString("status"),
                        ts(rs, "scheduled_date"), rs.getString("venue_name"),
                        (Integer) rs.getObject("confirmed_capacity"), uuid(rs, "venue_id"),
                        uuid(rs, "linked_marketplace_event_id")),
                showId, promoterId).stream().findFirst();
    }

    @Override
    public List<ContractRow> contractsOfShow(UUID promoterId, UUID showId, UUID eventId) {
        return jdbc.query("""
                SELECT id, reference_number, type, status, party_b_name, fee_amount, fee_currency
                  FROM contracts
                 WHERE promoter_id = ? AND (show_id = ? OR (?::uuid IS NOT NULL AND linked_event_id = ?::uuid))
                 ORDER BY updated_at DESC""",
                CONTRACT_ROW, promoterId, showId, eventId, eventId);
    }

    @Override
    public List<EmailRow> emailsOfShow(UUID promoterId, UUID showId, UUID eventId) {
        return jdbc.query("""
                SELECT id, subject, from_name, from_address, classification, processing_status, received_at
                  FROM email_messages
                 WHERE promoter_id = ? AND (show_id = ? OR (?::uuid IS NOT NULL AND event_id = ?::uuid))
                 ORDER BY received_at DESC LIMIT 50""",
                EMAIL_ROW, promoterId, showId, eventId, eventId);
    }

    @Override
    public List<InstallmentRow> installmentsOfShow(UUID promoterId, UUID showId, UUID eventId) {
        return jdbc.query("""
                SELECT pi.id, pi.linked_contract_id, pi.purpose, pi.amount, pi.currency, pi.due_date, pi.status
                  FROM payment_installments pi
                  JOIN contracts c ON c.id = pi.linked_contract_id
                 WHERE pi.promoter_id = ?
                   AND (c.show_id = ? OR (?::uuid IS NOT NULL AND c.linked_event_id = ?::uuid))
                 ORDER BY pi.due_date""",
                (rs, n) -> new InstallmentRow(uuid(rs, "id"), uuid(rs, "linked_contract_id"), rs.getString("purpose"),
                        rs.getBigDecimal("amount"), rs.getString("currency"),
                        rs.getDate("due_date").toLocalDate(), rs.getString("status")),
                promoterId, showId, eventId, eventId);
    }

    @Override
    public Optional<RiderRow> riderOfEvent(UUID eventId) {
        if (eventId == null) return Optional.empty();
        return jdbc.query("""
                SELECT COUNT(*) FILTER (WHERE e.required)                        AS required_total,
                       COUNT(*) FILTER (WHERE e.required AND NOT e.confirmed)    AS required_unconfirmed
                  FROM event_rider_checklists c
             LEFT JOIN checklist_entries e ON e.checklist_id = c.id
                 WHERE c.event_id = ?
              GROUP BY c.id""",
                (rs, n) -> new RiderRow(rs.getInt("required_total"), rs.getInt("required_unconfirmed")),
                eventId).stream().findFirst();
    }

    @Override
    public List<TaskRow> openTasksOfEvent(UUID promoterId, UUID eventId) {
        if (eventId == null) return List.of();
        return jdbc.query("""
                SELECT id, title, start_at FROM agenda_entries
                 WHERE promoter_id = ? AND type = 'TASK' AND completed = false AND is_cancelled = false
                   AND linked_entity_type = 'EVENT' AND linked_entity_id = ?
                 ORDER BY start_at NULLS LAST LIMIT 50""",
                (rs, n) -> new TaskRow(uuid(rs, "id"), rs.getString("title"), ts(rs, "start_at")),
                promoterId, eventId);
    }

    @Override
    public List<String> artistNamesOfEvent(UUID eventId) {
        if (eventId == null) return List.of();
        return jdbc.queryForList("""
                SELECT a.name FROM event_artists ea JOIN artists a ON a.id = ea.artist_id
                 WHERE ea.event_id = ? ORDER BY ea.position""", String.class, eventId);
    }

    @Override
    public UnassignedRows unassigned(UUID promoterId, int limit) {
        List<EmailRow> emails = jdbc.query("""
                SELECT id, subject, from_name, from_address, classification, processing_status, received_at
                  FROM email_messages WHERE promoter_id = ? AND link_status = 'UNASSIGNED'
                 ORDER BY received_at DESC LIMIT ?""", EMAIL_ROW, promoterId, limit);
        List<ContractRow> contracts = jdbc.query("""
                SELECT id, reference_number, type, status, party_b_name, fee_amount, fee_currency
                  FROM contracts WHERE promoter_id = ? AND link_status = 'UNASSIGNED'
                 ORDER BY updated_at DESC LIMIT ?""", CONTRACT_ROW, promoterId, limit);
        int emailCount = count("SELECT COUNT(*) FROM email_messages WHERE promoter_id = ? AND link_status = 'UNASSIGNED'", promoterId);
        int contractCount = count("SELECT COUNT(*) FROM contracts WHERE promoter_id = ? AND link_status = 'UNASSIGNED'", promoterId);
        return new UnassignedRows(emails, contracts, emailCount, contractCount);
    }

    private int count(String sql, Object... args) {
        Integer n = jdbc.queryForObject(sql, Integer.class, args);
        return n == null ? 0 : n;
    }

    @Override
    public SearchRows search(UUID promoterId, String query, int limit) {
        String like = "%" + escapeLike(query.trim()) + "%";
        List<SearchHit> shows = jdbc.query("""
                SELECT id, name, venue_name FROM shows
                 WHERE promoter_id = ? AND (name ILIKE ? ESCAPE '\\' OR venue_name ILIKE ? ESCAPE '\\')
                 ORDER BY scheduled_date DESC NULLS LAST LIMIT ?""",
                (rs, n) -> new SearchHit(rs.getString("id"), rs.getString("name"), rs.getString("venue_name")),
                promoterId, like, like, limit);
        List<SearchHit> artists = jdbc.query("""
                SELECT id, name, origin FROM artists
                 WHERE promoter_id = ? AND name ILIKE ? ESCAPE '\\' ORDER BY name LIMIT ?""",
                (rs, n) -> new SearchHit(rs.getString("id"), rs.getString("name"), rs.getString("origin")),
                promoterId, like, limit);
        List<SearchHit> contracts = jdbc.query("""
                SELECT id, reference_number, party_b_name FROM contracts
                 WHERE promoter_id = ? AND (reference_number ILIKE ? ESCAPE '\\' OR party_b_name ILIKE ? ESCAPE '\\')
                 ORDER BY updated_at DESC LIMIT ?""",
                (rs, n) -> new SearchHit(rs.getString("id"), rs.getString("reference_number"), rs.getString("party_b_name")),
                promoterId, like, like, limit);
        List<SearchHit> emails = jdbc.query("""
                SELECT id, subject, from_name, from_address FROM email_messages
                 WHERE promoter_id = ? AND (subject ILIKE ? ESCAPE '\\' OR from_name ILIKE ? ESCAPE '\\' OR from_address ILIKE ? ESCAPE '\\')
                 ORDER BY received_at DESC LIMIT ?""",
                (rs, n) -> new SearchHit(rs.getString("id"), rs.getString("subject"),
                        rs.getString("from_name") != null ? rs.getString("from_name") : rs.getString("from_address")),
                promoterId, like, like, like, limit);
        return new SearchRows(shows, artists, contracts, emails);
    }

    private static String escapeLike(String s) {
        return s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    @Override
    public Optional<EmailText> emailText(UUID emailId, UUID promoterId) {
        return jdbc.query("""
                SELECT subject, body_text, from_name, link_status FROM email_messages
                 WHERE id = ? AND promoter_id = ?""",
                (rs, n) -> new EmailText(rs.getString("subject"), rs.getString("body_text"),
                        rs.getString("from_name"), rs.getString("link_status")),
                emailId, promoterId).stream().findFirst();
    }

    @Override
    public List<ShowSuggestionScorer.Candidate> openShowCandidates(UUID promoterId) {
        record Row(UUID id, String name, String venue, UUID eventId) {}
        List<Row> rows = jdbc.query("""
                SELECT id, name, venue_name, linked_marketplace_event_id FROM shows
                 WHERE promoter_id = ? AND status NOT IN ('LIQUIDADO', 'CANCELADO')
                 ORDER BY scheduled_date DESC NULLS LAST LIMIT 200""",
                (rs, n) -> new Row(uuid(rs, "id"), rs.getString("name"), rs.getString("venue_name"),
                        uuid(rs, "linked_marketplace_event_id")),
                promoterId);

        // Cartel de todos los eventos implicados, en una sola consulta (sin N+1).
        Set<UUID> eventIds = new HashSet<>();
        rows.forEach(r -> { if (r.eventId() != null) eventIds.add(r.eventId()); });
        Map<UUID, List<String>> artistsByEvent = new HashMap<>();
        if (!eventIds.isEmpty()) {
            String in = String.join(",", Collections.nCopies(eventIds.size(), "?"));
            jdbc.query("SELECT ea.event_id, a.name FROM event_artists ea JOIN artists a ON a.id = ea.artist_id "
                            + "WHERE ea.event_id IN (" + in + ") ORDER BY ea.position",
                    rs -> {
                        artistsByEvent.computeIfAbsent(uuid(rs, "event_id"), k -> new ArrayList<>()).add(rs.getString("name"));
                    },
                    eventIds.toArray());
        }
        return rows.stream()
                .map(r -> new ShowSuggestionScorer.Candidate(r.id(), r.name(), r.venue(),
                        artistsByEvent.getOrDefault(r.eventId(), List.of())))
                .toList();
    }
}
