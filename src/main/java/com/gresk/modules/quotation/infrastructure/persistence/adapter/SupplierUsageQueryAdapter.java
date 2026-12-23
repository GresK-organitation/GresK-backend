package com.gresk.modules.quotation.infrastructure.persistence.adapter;

import com.gresk.modules.quotation.domain.model.SupplierUsageLine;
import com.gresk.modules.quotation.domain.model.SupplierUsageSummary;
import com.gresk.modules.quotation.domain.port.out.SupplierUsageQueryPort;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.SupplierId;
import com.gresk.shared.domain.valueobject.Money;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Lee las líneas de cotización con el título y la fecha de su concierto ({@code events}), para poder ordenar y paginar en la base de datos. */
@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SupplierUsageQueryAdapter implements SupplierUsageQueryPort {

    /** Las líneas con proveedor de la promotora. Una línea con proveedor tiene siempre precio. */
    private static final String USED = """
             FROM quote_lines ql
             JOIN event_quotes q ON q.id = ql.quote_id
             JOIN events e ON e.id = q.event_id
            WHERE q.promoter_id = :promoterId AND ql.supplier_id IS NOT NULL AND ql.unit_cost_amount IS NOT NULL
            """;

    private final JdbcClient jdbc;

    @Override
    public PageResult<SupplierUsageSummary> summarize(PromoterId promoterId, PageQuery page) {
        long total = jdbc.sql("SELECT count(DISTINCT ql.supplier_id)" + USED).param("promoterId", promoterId.value()).query(Long.class).single();
        Map<UUID, List<Money>> totals = totals(promoterId);
        List<SupplierUsageSummary> summaries = jdbc.sql("""
                SELECT ql.supplier_id, count(DISTINCT q.event_id) AS events_count, max(e.event_date) AS last_used_at,
                       (array_agg(e.title ORDER BY e.event_date DESC NULLS LAST, e.id))[1] AS last_event_title
                """ + USED + """
                 GROUP BY ql.supplier_id
                 ORDER BY last_used_at DESC NULLS LAST, ql.supplier_id
                 LIMIT :limit OFFSET :offset
                """)
                .param("promoterId", promoterId.value()).param("limit", page.size()).param("offset", page.offset())
                .query((rs, row) -> {
                    UUID supplier = rs.getObject("supplier_id", UUID.class);
                    return new SupplierUsageSummary(supplier, rs.getInt("events_count"), totals.get(supplier), instant(rs, "last_used_at"),
                            rs.getString("last_event_title"));
                }).list();
        return new PageResult<>(summaries, page, total);
    }

    @Override
    public PageResult<SupplierUsageLine> findLines(PromoterId promoterId, SupplierId supplierId, PageQuery page) {
        String lines = USED + " AND ql.supplier_id = :supplierId";
        long total = jdbc.sql("SELECT count(*)" + lines).param("promoterId", promoterId.value()).param("supplierId", supplierId.value())
                .query(Long.class).single();
        List<SupplierUsageLine> found = jdbc.sql("""
                SELECT e.id AS event_id, e.title, e.event_date, ql.description, ql.quantity, ql.unit_cost_amount, ql.unit_cost_currency
                """ + lines + " ORDER BY e.event_date DESC NULLS LAST, e.id, ql.position LIMIT :limit OFFSET :offset")
                .param("promoterId", promoterId.value()).param("supplierId", supplierId.value())
                .param("limit", page.size()).param("offset", page.offset())
                .query((rs, row) -> new SupplierUsageLine(rs.getObject("event_id", UUID.class), rs.getString("title"), instant(rs, "event_date"),
                        rs.getString("description"), rs.getInt("quantity"), Money.of(rs.getBigDecimal("unit_cost_amount"), rs.getString("unit_cost_currency"))))
                .list();
        return new PageResult<>(found, page, total);
    }

    /** Lo presupuestado con cada proveedor, sin mezclar monedas. */
    private Map<UUID, List<Money>> totals(PromoterId promoterId) {
        Map<UUID, List<Money>> totals = new HashMap<>();
        jdbc.sql("SELECT ql.supplier_id, ql.unit_cost_currency, sum(ql.unit_cost_amount * ql.quantity) AS total" + USED
                        + " GROUP BY ql.supplier_id, ql.unit_cost_currency ORDER BY total DESC")
                .param("promoterId", promoterId.value())
                .query((ResultSet rs) -> {
                    totals.computeIfAbsent(rs.getObject("supplier_id", UUID.class), supplier -> new ArrayList<>())
                            .add(Money.of(rs.getBigDecimal("total"), rs.getString("unit_cost_currency")));
                });
        return totals;
    }

    private static Instant instant(ResultSet rs, String column) throws SQLException {
        Timestamp timestamp = rs.getTimestamp(column);
        return timestamp == null ? null : timestamp.toInstant();
    }
}
