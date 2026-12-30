package com.gresk.support;

import org.testcontainers.containers.PostgreSQLContainer;

import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * PostgreSQL 15 único para toda la suite de integración. Arranca una vez, al cargarse la clase,
 * y Testcontainers lo elimina cuando termina la JVM.
 */
public final class SharedPostgres {

    public static final PostgreSQLContainer<?> CONTAINER = new PostgreSQLContainer<>("postgres:15-alpine");

    static {
        CONTAINER.start();
    }

    private SharedPostgres() {}

    /** Crea una base de datos vacía en el mismo servidor y devuelve su URL JDBC. */
    public static String createEmptyDatabase(String name) {
        try (var connection = DriverManager.getConnection(
                     CONTAINER.getJdbcUrl(), CONTAINER.getUsername(), CONTAINER.getPassword());
             var statement = connection.createStatement()) {
            statement.execute("CREATE DATABASE " + name);
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo crear la base de datos " + name, e);
        }
        return CONTAINER.getJdbcUrl().replace("/" + CONTAINER.getDatabaseName(), "/" + name);
    }
}
