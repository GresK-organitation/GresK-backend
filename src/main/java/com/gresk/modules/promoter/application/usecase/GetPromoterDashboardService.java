package com.gresk.modules.promoter.application.usecase;

import com.gresk.modules.promoter.application.dto.PromoterDashboard;
import com.gresk.modules.promoter.application.port.in.GetPromoterDashboardUseCase;
import com.gresk.modules.promoter.domain.model.Promoter;
import com.gresk.modules.promoter.domain.port.out.CityDemandPort;
import com.gresk.modules.promoter.domain.port.out.PromoterStatsPort;
import com.gresk.shared.domain.valueobject.CitySlug;
import io.micrometer.core.annotation.Timed;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetPromoterDashboardService implements GetPromoterDashboardUseCase {

    private static final Duration NEW_VOTES_WINDOW = Duration.ofDays(7);

    private final ActivePromoters promoters;
    private final PromoterProfileAssembler assembler;
    private final PromoterStatsPort stats;
    private final CityDemandPort demand;

    @Override
    @Timed("gresk.usecase")
    public PromoterDashboard execute(UUID promoterId) {
        Promoter promoter = promoters.get(promoterId);
        CitySlug city = promoter.citySlug();
        return new PromoterDashboard(assembler.toProfile(promoter), stats.statsOf(promoter.getId()),
                demand.countLeads(city), demand.countNewVotes(city, Instant.now().minus(NEW_VOTES_WINDOW)));
    }
}
