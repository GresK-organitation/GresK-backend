package com.gresk.modules.passport.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class LoyaltyLevelTest {

    @ParameterizedTest
    @CsvSource({"0, BRONZE", "2, BRONZE", "3, SILVER", "7, SILVER", "8, GOLD", "14, GOLD", "15, PLATINUM", "200, PLATINUM"})
    void elNivelDependeDeLosSellosActivos(long stamps, LoyaltyLevel expected) {
        assertThat(LoyaltyLevel.forStamps(stamps)).isEqualTo(expected);
    }

    @Test
    void losNivelesVanEnOrden() {
        assertThat(LoyaltyLevel.GOLD.isAtLeast(LoyaltyLevel.SILVER)).isTrue();
        assertThat(LoyaltyLevel.GOLD.isAtLeast(LoyaltyLevel.GOLD)).isTrue();
        assertThat(LoyaltyLevel.SILVER.isAtLeast(LoyaltyLevel.GOLD)).isFalse();
    }
}
