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

    private final DemandVotePolicy policy = new DemandVotePolicy(List.of(25, 50, 100, 250), 10, 28);

    @Test
    void reachedThreshold_esElMayorQueYaSeHaAlcanzado() {
        assertEquals(Optional.empty(), policy.reachedThreshold(24));
        assertEquals(Optional.of(25), policy.reachedThreshold(25));
        assertEquals(Optional.of(100), policy.reachedThreshold(120));
    }

    @Test
    void nextThreshold_esElPrimeroQueFalta() {
        assertEquals(Optional.of(25), policy.nextThreshold(24));
        assertEquals(Optional.of(50), policy.nextThreshold(25));
        assertEquals(Optional.empty(), policy.nextThreshold(250));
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
