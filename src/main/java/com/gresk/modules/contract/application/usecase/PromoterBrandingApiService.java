package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.api.PromoterBrandingApi;
import com.gresk.modules.contract.domain.model.valueobject.Logo;
import com.gresk.modules.contract.domain.port.out.BrandingRepositoryPort;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class PromoterBrandingApiService implements PromoterBrandingApi {

    private final BrandingRepositoryPort brandings;

    @Override
    public Optional<byte[]> findLogo(UUID promoterId) {
        return Optional.ofNullable(brandings.branding(PromoterId.of(promoterId)).logoId()).flatMap(brandings::logo).map(Logo::content);
    }
}
