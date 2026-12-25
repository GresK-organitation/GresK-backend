package com.gresk.modules.promoter.application.usecase;

import com.gresk.modules.promoter.application.port.in.GetBringThemBoardUseCase;
import com.gresk.modules.promoter.application.query.BringThemBoardQuery;
import com.gresk.modules.promoter.domain.exception.PromoterNotFoundException;
import com.gresk.modules.promoter.domain.model.CityDemandLead;
import com.gresk.modules.promoter.domain.port.out.CityDemandPort;
import com.gresk.modules.promoter.domain.port.out.PromoterRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.CitySlug;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetBringThemBoardService implements GetBringThemBoardUseCase {

    private static final int DEFAULT_LIMIT = 20;

    private final CityDemandPort demand;
    private final PromoterRepository promoters;

    @Override
    public List<CityDemandLead> execute(BringThemBoardQuery query) {
        int limit = query.limit() > 0 ? PageQuery.limit(query.limit()) : DEFAULT_LIMIT;
        return demand.findLeads(resolveCity(query), Math.max(query.minVotes(), 1), limit);
    }

    private CitySlug resolveCity(BringThemBoardQuery query) {
        if (query.city() != null && !query.city().isBlank()) return CitySlug.fromRaw(query.city());
        PromoterId id = PromoterId.of(query.promoterId());
        return promoters.findById(id).orElseThrow(() -> new PromoterNotFoundException(id)).citySlug();
    }
}
