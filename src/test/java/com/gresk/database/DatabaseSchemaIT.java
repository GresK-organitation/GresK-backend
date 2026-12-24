package com.gresk.database;

import com.gresk.support.AbstractIntegrationTest;
import com.gresk.support.SharedPostgres;
import jakarta.persistence.EntityManagerFactory;
import org.flywaydb.core.Flyway;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.metamodel.MappingMetamodel;
import org.hibernate.metamodel.mapping.ModelPart;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/** Las normas del esquema que explica {@code docs/database.md}. Una migración que se las salte rompe el build. */
class DatabaseSchemaIT extends AbstractIntegrationTest {

    private static final Pattern QUOTED = Pattern.compile("'([^']+)'");

    @Autowired private JdbcTemplate jdbc;
    @Autowired private EntityManagerFactory entityManagerFactory;

    @Test
    @DisplayName("Restricciones e índices llevan su prefijo y el nombre de su tabla")
    void nombres() {
        assertThat(strings("""
                SELECT c.conname FROM pg_constraint c JOIN pg_class t ON t.oid = c.conrelid
                 WHERE c.connamespace = 'public'::regnamespace AND t.relname <> 'flyway_schema_history' AND c.contype IN ('p', 'f', 'u', 'c')
                   AND NOT starts_with(c.conname, CASE c.contype WHEN 'p' THEN 'pk_' WHEN 'f' THEN 'fk_' WHEN 'u' THEN 'uq_' ELSE 'ck_' END || t.relname)
                UNION ALL
                SELECT i.relname FROM pg_index x JOIN pg_class i ON i.oid = x.indexrelid JOIN pg_class t ON t.oid = x.indrelid
                 WHERE i.relnamespace = 'public'::regnamespace AND t.relname <> 'flyway_schema_history' AND NOT x.indisprimary
                   AND NOT starts_with(i.relname, CASE WHEN x.indisunique THEN 'uq_' ELSE 'idx_' END || t.relname)""")).isEmpty();
    }

    @Test
    @DisplayName("Toda clave foránea tiene un índice que empieza por su columna")
    void clavesForaneasConIndice() {
        assertThat(strings("""
                SELECT c.conname FROM pg_constraint c
                 WHERE c.contype = 'f' AND c.connamespace = 'public'::regnamespace
                   AND NOT EXISTS (SELECT 1 FROM pg_index x WHERE x.indrelid = c.conrelid AND x.indkey[0] = c.conkey[1]
                        AND (x.indpred IS NULL OR pg_get_expr(x.indpred, x.indrelid) = (SELECT '(' || a.attname || ' IS NOT NULL)'
                             FROM pg_attribute a WHERE a.attrelid = c.conrelid AND a.attnum = c.conkey[1])))""")).isEmpty();
    }

    @Test
    @DisplayName("Los instantes son TIMESTAMPTZ")
    void instantesConZona() {
        assertThat(strings("""
                SELECT table_name || '.' || column_name FROM information_schema.columns
                 WHERE table_schema = 'public' AND data_type = 'timestamp without time zone' AND table_name <> 'flyway_schema_history'"""))
                .isEmpty();
    }

    @Test
    @DisplayName("Cada @Version tiene una columna BIGINT NOT NULL DEFAULT 0")
    void versiones() {
        TreeSet<String> versions = new TreeSet<>();
        metamodel().forEachEntityDescriptor(entity -> {
            if (entity.isVersioned()) {
                versions.add(entity.getVersionMapping().getContainingTableExpression() + "." + entity.getVersionMapping().getSelectionExpression());
            }
        });
        assertThat(versions).contains("events.version", "clause_templates.lock_version");
        assertThat(strings("""
                SELECT table_name || '.' || column_name FROM information_schema.columns
                 WHERE table_schema = 'public' AND data_type = 'bigint' AND is_nullable = 'NO' AND column_default = '0'""")).containsAll(versions);
    }

    @Test
    @DisplayName("Cada columna que guarda un enum admite exactamente sus valores")
    void enums() {
        Map<String, TreeSet<String>> expected = new TreeMap<>();
        metamodel().forEachEntityDescriptor(entity -> {
            for (int i = 0; i < entity.getNumberOfAttributeMappings(); i++) enumsOf(entity.getAttributeMapping(i), expected);
        });
        metamodel().forEachCollectionDescriptor(collection -> enumsOf(collection.getAttributeMapping().getElementDescriptor(), expected));
        Map<String, TreeSet<String>> actual = new TreeMap<>();
        jdbc.query("""
                SELECT t.relname || '.' || a.attname, pg_get_constraintdef(c.oid) FROM pg_constraint c
                  JOIN pg_class t ON t.oid = c.conrelid JOIN pg_attribute a ON a.attrelid = t.oid AND a.attnum = c.conkey[1]
                 WHERE c.contype = 'c' AND c.connamespace = 'public'::regnamespace AND c.conname = 'ck_' || t.relname || '_' || a.attname""",
                row -> {
                    actual.put(row.getString(1), QUOTED.matcher(row.getString(2)).results().map(value -> value.group(1))
                            .collect(Collectors.toCollection(TreeSet::new)));
                });
        assertThat(expected).hasSizeGreaterThan(50);
        assertThat(actual).containsAllEntriesOf(expected);
    }

    @Test
    @DisplayName("Las migraciones de producción traen el catálogo, pero ninguna cuenta ni dato de ejemplo")
    void produccionSinDatosDemo() {
        JdbcTemplate production = migrated("schema_production", "classpath:db/migration");
        for (String table : List.of("accounts", "promoters", "artists", "events")) {
            assertThat(production.queryForObject("SELECT count(*) FROM " + table, Long.class)).as(table).isZero();
        }
        for (String table : List.of("clause_templates", "contract_blueprints", "geo_cities")) {
            assertThat(production.queryForObject("SELECT count(*) FROM " + table, Long.class)).as(table).isPositive();
        }
    }

    @Test
    @DisplayName("Los datos de ejemplo cumplen el esquema y se pueden volver a cargar")
    void datosDeEjemplo() {
        JdbcTemplate development = migrated("schema_development", "classpath:db/migration", "classpath:db/seed-dev");
        String count = "SELECT (SELECT count(*) FROM promoters) + (SELECT count(*) FROM event_artists)";
        assertThat(development.queryForObject(count, Long.class)).isEqualTo(7);

        new ResourceDatabasePopulator(new ClassPathResource("db/seed-dev/R__demo_data.sql")).execute(development.getDataSource());

        assertThat(development.queryForObject(count, Long.class)).isEqualTo(7);
    }

    private static JdbcTemplate migrated(String database, String... locations) {
        var dataSource = new DriverManagerDataSource(SharedPostgres.createEmptyDatabase(database), SharedPostgres.CONTAINER.getUsername(),
                SharedPostgres.CONTAINER.getPassword());
        Flyway.configure().dataSource(dataSource).locations(locations).load().migrate();
        return new JdbcTemplate(dataSource);
    }

    private static void enumsOf(ModelPart part, Map<String, TreeSet<String>> found) {
        part.forEachSelectable((index, column) -> {
            Class<?> type = column.getJdbcMapping().getMappedJavaType().getJavaTypeClass();
            if (type.isEnum()) {
                found.put(column.getContainingTableExpression() + "." + column.getSelectionExpression(),
                        Arrays.stream(type.getEnumConstants()).map(value -> ((Enum<?>) value).name()).collect(Collectors.toCollection(TreeSet::new)));
            }
        });
    }

    private MappingMetamodel metamodel() {
        return entityManagerFactory.unwrap(SessionFactoryImplementor.class).getMappingMetamodel();
    }

    private List<String> strings(String sql) {
        return jdbc.queryForList(sql, String.class);
    }
}
