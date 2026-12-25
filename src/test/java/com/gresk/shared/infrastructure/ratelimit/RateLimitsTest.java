package com.gresk.shared.infrastructure.ratelimit;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.EnumMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

class RateLimitsTest {

    private final RateLimits limits = new RateLimits(rules(2, Duration.ofMinutes(10)));

    @Test
    void cuentaPorClaveYPorLimite() {
        limits.check(RateLimit.LOGIN_EMAIL, "a@example.com");
        limits.check(RateLimit.LOGIN_EMAIL, " A@example.com");   // la misma

        var rejected = catchThrowableOfType(RateLimitExceededException.class,
                () -> limits.check(RateLimit.LOGIN_EMAIL, "a@example.com"));

        assertThat(rejected.retryAfterSeconds()).isBetween(1L, 600L);
        assertThatNoException().isThrownBy(() -> limits.check(RateLimit.LOGIN_EMAIL, "b@example.com"));
        assertThatNoException().isThrownBy(() -> limits.check(RateLimit.REGISTER_EMAIL, "a@example.com"));
    }

    @Test
    void alPasarElPeriodoSePuedeOtraVez() throws InterruptedException {
        RateLimits brief = new RateLimits(rules(1, Duration.ofMillis(100)));
        brief.check(RateLimit.LOGIN_IP, "ip");
        Thread.sleep(150);
        assertThatNoException().isThrownBy(() -> brief.check(RateLimit.LOGIN_IP, "ip"));
    }

    @Test
    void siFaltaConfigurarUnLimiteNoArranca() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new RateLimitProperties(Map.of(RateLimit.LOGIN_IP, new RateLimitProperties.Rule(1, Duration.ofMinutes(1)))))
                .withMessageContaining("WEBHOOK_IP");
    }

    private static RateLimitProperties rules(int limit, Duration period) {
        Map<RateLimit, RateLimitProperties.Rule> rules = new EnumMap<>(RateLimit.class);
        for (RateLimit each : RateLimit.values()) rules.put(each, new RateLimitProperties.Rule(limit, period));
        return new RateLimitProperties(rules);
    }
}
