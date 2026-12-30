package com.gresk;

import com.gresk.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;

/**
 * Smoke test: el contexto completo arranca contra un PostgreSQL real
 * (Testcontainers) con todas las migraciones Flyway aplicadas.
 * Requiere Docker en ejecución.
 */
class GreskBackendApplicationIT extends AbstractIntegrationTest {

	@Test
	void contextLoads() {
	}

}
