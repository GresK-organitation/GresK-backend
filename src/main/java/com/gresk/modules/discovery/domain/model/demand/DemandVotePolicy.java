package com.gresk.modules.discovery.domain.model.demand;

import com.gresk.modules.discovery.domain.exception.ArtistNotEligibleForDemandException;
import com.gresk.modules.discovery.domain.model.profile.SizeTier;

import java.util.List;
import java.util.Optional;

/**
 * Las reglas de los votos de «Bring Them», configurables.
 *
 * @param cityThresholds      votos en una ciudad que quedan apuntados como hito
 * @param dailyVoteCapPerUser votos que puede dar una persona en 24 horas
 * @param heatmapWindowDays   días que cuentan como recientes en el mapa
 */
public record DemandVotePolicy(List<Integer> cityThresholds, int dailyVoteCapPerUser, int heatmapWindowDays) {

    public DemandVotePolicy {
        cityThresholds = cityThresholds.stream().sorted().toList();
        if (dailyVoteCapPerUser <= 0) {
            throw new IllegalArgumentException("dailyVoteCapPerUser must be positive");
        }
        if (heatmapWindowDays <= 0) {
            throw new IllegalArgumentException("heatmapWindowDays must be positive");
        }
    }

    public void assertEligible(SizeTier tier) {
        if (!tier.isDemandVoteEligible()) {
            throw new ArtistNotEligibleForDemandException(tier);
        }
    }

    /** El mayor umbral que se pasa al ir de un número de votos al otro. */
    public Optional<Integer> crossedThreshold(long countBefore, long countAfter) {
        Integer crossed = null;
        for (int threshold : cityThresholds) {
            if (countBefore < threshold && countAfter >= threshold) {
                crossed = threshold;
            }
        }
        return Optional.ofNullable(crossed);
    }

    public boolean isWithinDailyCap(long votesRaisedToday) {
        return votesRaisedToday < dailyVoteCapPerUser;
    }

    /** El siguiente umbral que le falta a una ciudad con esos votos. */
    public Optional<Integer> nextThreshold(long votes) {
        return cityThresholds.stream().filter(threshold -> threshold > votes).findFirst();
    }
}
