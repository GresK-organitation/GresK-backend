package com.gresk.modules.passport.domain.model;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class DigitalPassportTest {

    @Test
    void empiezaEnBronceYElNivelSubeYBajaConLosSellos() {
        DigitalPassport passport = DigitalPassport.createFor(UUID.randomUUID());
        assertThat(passport.getCurrentLevel()).isEqualTo(LoyaltyLevel.BRONZE);

        passport.applyStamps(8);
        assertThat(passport.getCurrentLevel()).isEqualTo(LoyaltyLevel.GOLD);
        passport.applyStamps(7);
        assertThat(passport.getCurrentLevel()).isEqualTo(LoyaltyLevel.SILVER);
    }
}
