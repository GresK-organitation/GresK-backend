package com.gresk.shared.infrastructure.security;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class JwtPropertiesTest {

    private final ApplicationContextRunner app = new ApplicationContextRunner().withUserConfiguration(Config.class);

    @Test
    void conUnSecretoDeMenosDe256BitsLaAplicacionNoArranca() {
        app.withPropertyValues("jwt.secret=" + "x".repeat(31)).run(context ->
                assertThat(context).getFailure().rootCause().hasMessageContaining("256 bits"));
        app.run(context -> assertThat(context).hasFailed());
    }

    @Test
    void conUnoDe256ArrancaYNoSeEscribeEnLosLogs() {
        app.withPropertyValues("jwt.secret=" + "x".repeat(32)).run(context -> {
            JwtProperties properties = context.getBean(JwtProperties.class);
            assertThat(properties.accessTokenTtl()).hasMinutes(15);
            assertThat(properties.toString()).doesNotContain("xxx");
        });
    }

    @EnableConfigurationProperties(JwtProperties.class)
    static class Config {}
}
