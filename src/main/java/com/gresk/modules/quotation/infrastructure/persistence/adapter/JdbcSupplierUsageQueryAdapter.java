package com.gresk.modules.quotation.infrastructure.persistence.adapter;

import com.gresk.modules.quotation.domain.port.out.SupplierUsageQueryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JdbcSupplierUsageQueryAdapter implements SupplierUsageQueryPort {

    private final JdbcTemplate jdbc;

    @Override
    public List<SupplierUsageSummary> summarize(UUID promoterId) {
        // Una fila por proveedor: nº de eventos distintos, gasto total y último evento donde se usó.
        return jdbc.query("""
                SELECT ql.supplier_id,
                       COUNT(DISTINCT q.event_id)                                   AS events_count,
                       COALESCE(SUM(ql.unit_cost_amount * ql.quantity), 0)         AS total_spent,
                       MAX(ql.unit_cost_currency)                                   AS currency,
                       MAX(e.event_date)                                            AS last_used_at,
                       (SELECT e2.title
                          FROM quote_lines ql2
                          JOIN event_quotes q2 ON q2.id = ql2.quote_id
                          JOIN events e2       ON e2.id = q2.event_id
                         WHERE ql2.supplier_id = ql.supplier_id AND q2.promoter_id = ?
                         ORDER BY e2.event_date DESC NULLS LAST LIMIT 1)            AS last_event_title
                  FROM quote_lines ql
                  JOIN event_quotes q ON q.id = ql.quote_id
                  JOIN events e       ON e.id = q.event_id
                 WHERE q.promoter_id = ? AND ql.supplier_id IS NOT NULL
                 GROUP BY ql.supplier_id
                """,
                (rs, i) -> new SupplierUsageSummary(
                        rs.getObject("supplier_id", UUID.class),
                        rs.getInt("events_count"),
                        rs.getBigDecimal("total_spent"),
                        rs.getString("currency"),
                        toInstant(rs.getTimestamp("last_used_at")),
                        rs.getString("last_event_title")),
                promoterId, promoterId);
    }

    @Override
    public List<SupplierUsageLine> linesOf(UUID promoterId, UUID supplierId) {
        return jdbc.query("""
                SELECT e.id AS event_id, e.title, e.event_date, ql.description, ql.quantity,
                       ql.unit_cost_amount, ql.unit_cost_currency
                  FROM quote_lines ql
                  JOIN event_quotes q ON q.id = ql.quote_id
                  JOIN events e       ON e.id = q.event_id
                 WHERE q.promoter_id = ? AND ql.supplier_id = ?
                 ORDER BY e.event_date DESC NULLS LAST, ql.description
                """,
                (rs, i) -> {
                    BigDecimal unit = rs.getBigDecimal("unit_cost_amount");
                    int qty = rs.getInt("quantity");
                    return new SupplierUsageLine(
                            rs.getObject("event_id", UUID.class), rs.getString("title"),
                            toInstant(rs.getTimestamp("event_date")), rs.getString("description"), qty,
                            unit, rs.getString("unit_cost_currency"),
                            unit != null ? unit.multiply(BigDecimal.valueOf(qty)) : null);
                },
                promoterId, supplierId);
    }

    private static java.time.Instant toInstant(Timestamp ts) {
        return ts != null ? ts.toInstant() : null;
    }
}
