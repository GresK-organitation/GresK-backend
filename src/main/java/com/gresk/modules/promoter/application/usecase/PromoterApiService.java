package com.gresk.modules.promoter.application.usecase;

import com.gresk.modules.promoter.api.PromoterApi;
import com.gresk.modules.promoter.api.PromoterView;
import com.gresk.modules.promoter.domain.model.Promoter;
import com.gresk.modules.promoter.domain.port.out.PromoterRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PromoterApiService implements PromoterApi {

    private final PromoterRepository promoters;
    private final ActivePromoters activePromoters;

    @Override
    public Optional<PromoterView> find(UUID promoterId) {
        return promoters.findById(PromoterId.of(promoterId)).map(PromoterApiService::toView);
    }

    @Override
    public boolean exists(UUID promoterId) {
        return promoters.existsById(PromoterId.of(promoterId));
    }

    @Override
    public void requireActive(UUID promoterId) {
        activePromoters.requireActive(promoterId);
    }

    private static PromoterView toView(Promoter promoter) {
        return new PromoterView(promoter.getId().value(), promoter.getName().value(), promoter.getEmail().value(),
                promoter.getAddress().city().value(), promoter.getAddress().country(), promoter.getLogoAssetId().value(),
                promoter.getMusicalGenres());
    }
}
