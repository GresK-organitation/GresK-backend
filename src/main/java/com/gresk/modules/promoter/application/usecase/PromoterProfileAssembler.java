package com.gresk.modules.promoter.application.usecase;

import com.gresk.modules.promoter.application.dto.PromoterProfile;
import com.gresk.modules.promoter.domain.model.Promoter;
import com.gresk.shared.domain.port.out.ImageUrlResolverPort;
import com.gresk.shared.domain.valueobject.Address;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class PromoterProfileAssembler {

    private final ImageUrlResolverPort images;

    PromoterProfile toProfile(Promoter promoter) {
        Address address = promoter.getAddress();
        return new PromoterProfile(promoter.getId().value(), promoter.getName().value(), promoter.getEmail().value(),
                address.street(), address.city().value(), address.country(), images.resolveOrDefault(promoter.getLogoAssetId()),
                promoter.getDescription().value(), promoter.getMusicalGenres(), promoter.getCreatedAt());
    }
}
