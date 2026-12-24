package com.gresk.modules.contract.integration;

import com.gresk.support.SharedPostgres;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationVersion;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** V118 sobre una base con datos anteriores: nada se pierde, la moneda queda limpia y el registro ya no se puede cambiar. */
class ContractMigrationIT {

    /** Datos como los que dejaba el código anterior. */
    private static final String OLD_DATA = """
            INSERT INTO contracts (id, promoter_id, type, status, reference_number, fee_amount, fee_currency) VALUES
                (md5('c1')::uuid, :promoter, 'PERFORMANCE', 'DRAFT', 'GRK-2025-001', 100, 'eur'),
                (md5('c2')::uuid, :promoter, 'PERFORMANCE', 'SENT', 'GRK-2025-002', 200, '€'),
                (md5('c3')::uuid, :promoter, 'PERFORMANCE', 'SIGNED', 'GRK-2025-003', 300, 'USD');
            INSERT INTO contract_versions (id, contract_id, version_number, status, party_a, party_b, financial_terms) VALUES
                (md5('v1')::uuid, md5('c1')::uuid, 2, 'SUPERSEDED', '{"name":"P","empty":false}', NULL, '{"feeAmount":100,"feeCurrency":"eur"}'),
                (md5('v2')::uuid, md5('c1')::uuid, 3, 'CURRENT', '{"name":"P"}', '{"name":"B","empty":false}', NULL);
            INSERT INTO contract_audit_trail (id, contract_id, action, actor) VALUES (md5('a1')::uuid, md5('c1')::uuid, 'CREATED', 'ana');
            """.replace(":promoter", "'11111111-1111-1111-1111-111111111101'");

    private static List<String> strings(JdbcTemplate jdbc, String sql) {
        return jdbc.queryForList(sql, String.class);
    }

    @Test
    @DisplayName("Los datos anteriores quedan listos para las reglas nuevas")
    void adaptsOldData() {
        var dataSource = new DriverManagerDataSource(SharedPostgres.createEmptyDatabase("contract_v118"), SharedPostgres.CONTAINER.getUsername(),
                SharedPostgres.CONTAINER.getPassword());
        Flyway.configure().dataSource(dataSource).target(MigrationVersion.fromVersion("117")).load().migrate();
        var jdbc = new JdbcTemplate(dataSource);
        jdbc.execute(OLD_DATA);

        Flyway.configure().dataSource(dataSource).target(MigrationVersion.fromVersion("118")).load().migrate();

        assertThat(strings(jdbc, "SELECT reference_number || ' ' || fee_amount || ' ' || fee_currency || ' ' || version FROM contracts ORDER BY 1"))
                .containsExactly("GRK-2025-001 100.00 EUR 0", "GRK-2025-002 200.00 EUR 0", "GRK-2025-003 300.00 USD 0");
        assertThat(strings(jdbc, "SELECT party_a::text FROM contract_versions ORDER BY version_number")).containsOnly("{\"name\": \"P\"}");
        assertThat(strings(jdbc, "SELECT party_b::text FROM contract_versions WHERE party_b IS NOT NULL")).containsExactly("{\"name\": \"B\"}");
        assertThat(strings(jdbc, "SELECT financial_terms ->> 'feeCurrency' FROM contract_versions WHERE version_number = 2")).containsExactly("EUR");
        assertThatThrownBy(() -> jdbc.update("UPDATE contracts SET fee_currency = 'x'")).isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> jdbc.update("DELETE FROM contract_audit_trail")).isInstanceOf(DataIntegrityViolationException.class);
        assertThat(strings(jdbc, "SELECT action FROM contract_audit_trail")).containsExactly("CREATED");
    }
}
