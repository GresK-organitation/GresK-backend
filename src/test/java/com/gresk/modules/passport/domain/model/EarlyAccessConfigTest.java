package com.gresk.modules.passport.domain.model;

import com.gresk.shared.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EarlyAccessConfigTest {

    private static final UUID EVENT = UUID.randomUUID();

    @Test
    void admiteDesdeElNivelMinimoSoloSiEstaActivado() {
        EarlyAccessConfig config = new EarlyAccessConfig(EVENT, true, LoyaltyLevel.SILVER, 10);

        assertThat(config.admits(LoyaltyLevel.BRONZE)).isFalse();
        assertThat(config.admits(LoyaltyLevel.SILVER)).isTrue();
        assertThat(config.admits(LoyaltyLevel.PLATINUM)).isTrue();
        assertThat(new EarlyAccessConfig(EVENT, false, LoyaltyLevel.BRONZE, 10).admits(LoyaltyLevel.PLATINUM)).isFalse();
    }

    @Test
    void elCupoNoPuedeSerNegativo() {
        assertThat(new EarlyAccessConfig(EVENT, true, LoyaltyLevel.SILVER, 0).quota()).isZero();
        assertThatThrownBy(() -> new EarlyAccessConfig(EVENT, true, LoyaltyLevel.SILVER, -1)).isInstanceOf(ValidationException.class);
    }
}
