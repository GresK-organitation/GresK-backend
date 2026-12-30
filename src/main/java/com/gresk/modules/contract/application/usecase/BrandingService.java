package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.application.dto.BrandingWithLogo;
import com.gresk.modules.contract.application.port.in.BrandingUseCase;
import com.gresk.modules.contract.domain.exception.ContractLogoNotFoundException;
import com.gresk.modules.contract.domain.model.valueobject.CompanyBranding;
import com.gresk.modules.contract.domain.model.valueobject.Logo;
import com.gresk.modules.contract.domain.port.out.CompanyProfileRepository;
import com.gresk.modules.contract.domain.port.out.LogoRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class BrandingService implements BrandingUseCase {

    private final CompanyProfileRepository companies;
    private final LogoRepository logos;

    @Override
    @Transactional(readOnly = true)
    public BrandingWithLogo find(UUID promoterId) {
        return withLogo(companies.findBranding(PromoterId.of(promoterId)));
    }

    @Override
    public BrandingWithLogo save(UUID promoterId, String accentColor, String footerText, boolean removeLogo) {
        PromoterId owner = PromoterId.of(promoterId);
        UUID logoId = removeLogo ? null : companies.findBranding(owner).logoId();
        return save(owner, new CompanyBranding(logoId, accentColor, footerText));
    }

    @Override
    public BrandingWithLogo uploadLogo(UUID promoterId, byte[] content) {
        PromoterId owner = PromoterId.of(promoterId);
        Logo logo = Logo.create(owner, content, LogoImages.requireUsable(content));
        logos.save(logo);
        return save(owner, companies.findBranding(owner).withLogo(logo.id()));
    }

    @Override
    @Transactional(readOnly = true)
    public Logo getLogo(UUID logoId, UUID promoterId) {
        return logos.findById(logoId).filter(logo -> logo.promoterId().value().equals(promoterId))
                .orElseThrow(() -> new ContractLogoNotFoundException(logoId));
    }

    private BrandingWithLogo save(PromoterId owner, CompanyBranding branding) {
        companies.saveBranding(owner, branding);
        return withLogo(branding);
    }

    private BrandingWithLogo withLogo(CompanyBranding branding) {
        return new BrandingWithLogo(branding, branding.logoId() == null ? null : logos.findById(branding.logoId()).orElse(null));
    }
}
