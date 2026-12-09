package com.gresk.modules.contract.domain.port.out;

import com.gresk.modules.contract.domain.model.valueobject.CompanyBranding;
import com.gresk.modules.contract.domain.model.valueobject.Logo;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;

import java.util.Optional;
import java.util.UUID;

public interface BrandingRepositoryPort {
    CompanyBranding branding(PromoterId promoterId);
    CompanyBranding save(PromoterId promoterId, CompanyBranding branding);
    UUID saveLogo(PromoterId promoterId, byte[] content, String contentType);
    Optional<Logo> logo(UUID logoId);
}
