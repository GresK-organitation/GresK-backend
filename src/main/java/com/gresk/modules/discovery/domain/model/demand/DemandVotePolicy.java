package com.gresk.modules.discovery.domain.model.demand;

import com.gresk.modules.discovery.domain.exception.ArtistNotEligibleForDemandException;
import com.gresk.modules.discovery.domain.model.profile.SizeTier;

import java.util.List;
import java.util.Optional;

/**
 * Política pura del dominio de voto de demanda: umbrales de ciudad que disparan
 * una alerta de demanda, tope diario de votos por usuario y elegibilidad
 * de artistas. Se inyecta como bean de Spring configurado desde
 * {@code application.yml} — el dominio nunca lee configuración directamente.
 */
public record DemandVotePolicy(List<Integer> cityThresholds, int dailyVoteCapPerUser, int heatmapWindowDays,
                                String defaultCountryCode) {

    public DemandVotePolicy {
        cityThresholds = cityThresholds == null ? List.of() : List.copyOf(cityThresholds);
        cityThresholds = cityThresholds.stream().sorted().toList();
        if (dailyVoteCapPerUser <= 0) {
            throw new IllegalArgumentException("dailyVoteCapPerUser must be positive");
        }
        if (heatmapWindowDays <= 0) {
            throw new IllegalArgumentException("heatmapWindowDays must be positive");
        }
    }

    public void assertEligible(SizeTier tier) {
        if (tier != null && !tier.isDemandVoteEligible()) {
            throw new ArtistNotEligibleForDemandException(tier);
        }
    }

    /**
     * Mayor umbral que {@code countAfter} ha alcanzado o superado y que
     * {@code countBefore} todavía no había alcanzado. {@code Optional.empty()}
     * si no se ha cruzado ningún umbral nuevo (incluye el caso de saltar
     * varios umbrales de golpe: se reporta solo el mayor).
     */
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
}
