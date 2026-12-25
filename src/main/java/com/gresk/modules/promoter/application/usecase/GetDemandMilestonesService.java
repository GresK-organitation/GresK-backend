package com.gresk.modules.promoter.application.usecase;

import com.gresk.modules.promoter.application.port.in.GetDemandMilestonesUseCase;
import com.gresk.modules.promoter.domain.model.CityDemandMilestone;
import com.gresk.modules.promoter.domain.model.Promoter;
import com.gresk.modules.promoter.domain.port.out.CityDemandPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetDemandMilestonesService implements GetDemandMilestonesUseCase {

    private static final Duration WINDOW = Duration.ofDays(30);

    private final ActivePromoters promoters;
    private final CityDemandPort demand;

    @Override
    public List<CityDemandMilestone> execute(UUID promoterId) {
        Promoter promoter = promoters.get(promoterId);
        return demand.findMilestones(promoter.getId(), promoter.citySlug(), Instant.now().minus(WINDOW));
    }
}
