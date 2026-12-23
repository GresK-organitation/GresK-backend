package com.gresk.modules.finance.integration;

import com.gresk.support.SharedPostgres;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationVersion;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** V117 sobre una base con datos anteriores: la numeración sigue, los importes no cambian y nada se pierde. */
class FinanceMigrationIT {

    /** Datos como los que dejaba el código anterior. Sin claves ajenas: aquí no importan el concierto ni el contrato. */
    private static final String OLD_DATA = """
            SET session_replication_role = replica;
            INSERT INTO event_financial_plans (id, promoter_id, linked_event_id) VALUES (md5('plan')::uuid, :promoter, md5('event')::uuid);
            INSERT INTO cost_lines (id, plan_id, category, subcategory, budgeted_amount, variable_percentage, currency) VALUES
                (md5('first')::uuid, md5('plan')::uuid, 'FIXED', 'OTHER', 100, NULL, 'eur'),
                (md5('second')::uuid, md5('plan')::uuid, 'VARIABLE', 'OTHER', NULL, 8.5, 'EUR'),
                (md5('third')::uuid, md5('plan')::uuid, 'FIXED', 'OTHER', 5, NULL, NULL);
            INSERT INTO invoices (id, promoter_id, linked_event_id, invoice_number, recipient_name, subtotal, tax_amount, total, currency, status, issue_date) VALUES
                (md5('i1')::uuid, :promoter, md5('event')::uuid, 'INV-2025-009', 'Marca', 100, 21, 121, 'eur', 'PAID', '2025-05-01'),
                (md5('i2')::uuid, :promoter, md5('event')::uuid, 'INV-2025-010', 'Marca', 10, 2.1, 12.1, 'EUR', 'CANCELLED', '2025-06-01'),
                (md5('i3')::uuid, :promoter, md5('event')::uuid, 'INV-2026-001', 'Marca', 10, 2.1, 12.1, 'EUR', 'DRAFT', '2099-01-01');
            INSERT INTO supplier_invoices (id, promoter_id, linked_event_id, linked_cost_line_id, amount, tax_amount, total, budgeted_amount_snapshot,
                                           deviation_percentage, deviation_exceeds_threshold, status)
                VALUES (md5('s')::uuid, :promoter, md5('event')::uuid, md5('first')::uuid, 100, 21, 121, 100, 21, true, 'PAID');
            INSERT INTO settlement_agreements (id, promoter_id, linked_contract_id, linked_event_id, deal_type, guaranteed_amount, currency, snapshotted_at, status)
                VALUES (md5('a')::uuid, :promoter, md5('contract')::uuid, md5('event')::uuid, 'FLAT_FEE', 500, 'EUR', now(), 'ACTIVE');
            INSERT INTO settlements (id, settlement_agreement_id, linked_event_id, promoter_id, status, deal_type, gross_box_office, net_box_office,
                                     artist_payable_amount, calculated_at) VALUES
                (md5('old')::uuid, md5('a')::uuid, md5('event')::uuid, :promoter, 'DRAFT', 'FLAT_FEE', 900, 900, 500, now() - interval '1 day'),
                (md5('new')::uuid, md5('a')::uuid, md5('event')::uuid, :promoter, 'DRAFT', 'FLAT_FEE', 1000, 1000, 500, now());
            INSERT INTO payment_installments (id, promoter_id, purpose, linked_settlement_id, amount, currency, due_date)
                VALUES (md5('p')::uuid, :promoter, 'AD_HOC', md5('new')::uuid, 500, 'EUR', '2026-01-01');
            """.replace(":promoter", "'11111111-1111-1111-1111-111111111101'");

    @Test
    @DisplayName("Los datos anteriores quedan listos para las reglas nuevas")
    void adaptsOldData() {
        var dataSource = new DriverManagerDataSource(SharedPostgres.createEmptyDatabase("finance_v117"), SharedPostgres.CONTAINER.getUsername(),
                SharedPostgres.CONTAINER.getPassword());
        Flyway.configure().dataSource(dataSource).target(MigrationVersion.fromVersion("116")).load().migrate();
        var jdbc = new JdbcTemplate(dataSource);
        jdbc.execute(OLD_DATA);

        Flyway.configure().dataSource(dataSource).target(MigrationVersion.fromVersion("117")).load().migrate();

        // La numeración sigue donde estaba, y una fecha futura no impide facturar hoy.
        assertThat(strings(jdbc, "SELECT series || ' ' || year || ' ' || last_number || ' ' || COALESCE(last_issue_date::text, '-') FROM invoice_counters ORDER BY year"))
                .containsExactly("SALES 2025 10 2025-06-01", "SALES 2026 1 -");
        assertThat(strings(jdbc, "SELECT invoice_number || ' ' || total || ' ' || currency || ' ' || status FROM invoices ORDER BY 1"))
                .containsExactly("INV-2025-009 121.00 EUR PAID", "INV-2025-010 12.10 EUR CANCELLED", "INV-2026-001 12.10 EUR ISSUED");
        assertThat(strings(jdbc, "SELECT COALESCE(currency, '-') FROM cost_lines ORDER BY position")).containsExactly("EUR", "-", "EUR");
        assertThat(jdbc.queryForObject("SELECT deviation_percentage FROM supplier_invoices WHERE NOT deviation_exceeds_threshold", BigDecimal.class))
                .isEqualByComparingTo("0");
        assertThat(strings(jdbc, "SELECT status || ' ' || gross_box_office || ' ' || ticketing_commission_deducted FROM settlements ORDER BY gross_box_office"))
                .containsExactly("VOIDED 900.00 0.00", "DRAFT 1000.00 0.00");
        assertThat(strings(jdbc, "SELECT purpose || ' ' || (linked_contract_id = md5('contract')::uuid) FROM payment_installments")).containsExactly("BALANCE true");
    }

    private static List<String> strings(JdbcTemplate jdbc, String sql) {
        return jdbc.queryForList(sql, String.class);
    }
}
