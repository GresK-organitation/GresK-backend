package com.gresk.modules.discovery.domain.model.demand;

import com.gresk.modules.discovery.domain.exception.ArtistNotEligibleForDemandException;
import com.gresk.modules.discovery.domain.model.profile.SizeTier;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DemandVotePolicyTest {

    private final DemandVotePolicy policy = new DemandVotePolicy(List.of(25, 50, 100, 250), 10, 28, "ES");

    @Test
    void crossedThreshold_exactamenteEnElUmbral() {
        assertEquals(Optional.of(25), policy.crossedThreshold(24, 25));
    }

    @Test
    void crossedThreshold_saltaVariosUmbralesDeGolpeDevuelveElMayor() {
        assertEquals(Optional.of(100), policy.crossedThreshold(40, 120));
    }

    @Test
    void crossedThreshold_sinCruceDevuelveVacio() {
        assertEquals(Optional.empty(), policy.crossedThreshold(30, 35));
    }

    @Test
    void crossedThreshold_yaPorEncimaAntesNoVuelveADispararse() {
        assertEquals(Optional.empty(), policy.crossedThreshold(30, 31));
    }

    @Test
    void assertEligible_bloqueaSoloEstablished() {
        assertThrows(ArtistNotEligibleForDemandException.class, () -> policy.assertEligible(SizeTier.ESTABLISHED));
        assertDoesNotThrow(() -> policy.assertEligible(SizeTier.EMERGING));
        assertDoesNotThrow(() -> policy.assertEligible(SizeTier.NO_SPOTIFY));
        assertDoesNotThrow(() -> policy.assertEligible(SizeTier.MICRO));
        assertDoesNotThrow(() -> policy.assertEligible(SizeTier.SMALL));
        assertDoesNotThrow(() -> policy.assertEligible(SizeTier.GROWING));
    }

    @Test
    void isWithinDailyCap_respetaElTope() {
        assertTrue(policy.isWithinDailyCap(9));
        assertTrue(!policy.isWithinDailyCap(10));
    }
}
