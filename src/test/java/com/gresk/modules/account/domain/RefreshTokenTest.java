package com.gresk.modules.account.domain;

import com.gresk.modules.account.domain.model.RefreshToken;
import com.gresk.shared.domain.Secrets;
import com.gresk.shared.domain.id.AccountId;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class RefreshTokenTest {

    private static final Instant NOW = Instant.parse("2026-12-22T10:00:00Z");
    private static final Duration TTL = Duration.ofDays(30);

    private final RefreshToken.Issued issued = RefreshToken.open(AccountId.of(UUID.randomUUID()), "Firefox", NOW, TTL);

    @Test
    void guardaElHashYNuncaElValor() {
        assertThat(issued.token().tokenHash()).isEqualTo(Secrets.sha256(issued.rawValue())).hasSize(64);
        assertThat(issued.toString()).doesNotContain(issued.rawValue());
        assertThat(issued.rawValue()).hasSizeGreaterThanOrEqualTo(43);
    }

    @Test
    void alRotarSigueLaFamiliaConOtroValorYCaducidadNueva() {
        var next = issued.token().rotate("Firefox", NOW.plusSeconds(60), TTL);

        assertThat(next.token().familyId()).isEqualTo(issued.token().familyId());
        assertThat(next.rawValue()).isNotEqualTo(issued.rawValue());
        assertThat(next.token().expiresAt()).isEqualTo(NOW.plusSeconds(60).plus(TTL));
    }

    @Test
    void caducaJustoAlCumplirElPlazo() {
        assertThat(issued.token().isExpired(NOW.plus(TTL).minusMillis(1))).isFalse();
        assertThat(issued.token().isExpired(NOW.plus(TTL))).isTrue();
    }

    @Test
    void elUserAgentSeGuardaSinSaltosDeLineaYRecortado() {
        var token = RefreshToken.open(issued.token().accountId(), "malo\n" + "x".repeat(400), NOW, TTL).token();

        assertThat(token.userAgent()).hasSize(255).doesNotContain("\n");
    }
}
