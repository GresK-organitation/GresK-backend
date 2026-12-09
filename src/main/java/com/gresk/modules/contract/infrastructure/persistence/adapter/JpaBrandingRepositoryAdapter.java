package com.gresk.modules.contract.infrastructure.persistence.adapter;

import com.gresk.modules.contract.domain.model.valueobject.CompanyBranding;
import com.gresk.modules.contract.domain.model.valueobject.ContractLayout;
import com.gresk.modules.contract.domain.model.valueobject.Logo;
import com.gresk.modules.contract.domain.port.out.BrandingRepositoryPort;
import com.gresk.modules.contract.infrastructure.persistence.entity.CompanyProfileEntity;
import com.gresk.modules.contract.infrastructure.persistence.entity.ContractLogoEntity;
import com.gresk.modules.contract.infrastructure.persistence.repository.CompanyProfileJpaRepository;
import com.gresk.modules.contract.infrastructure.persistence.repository.ContractLogoJpaRepository;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class JpaBrandingRepositoryAdapter implements BrandingRepositoryPort {

    private final CompanyProfileJpaRepository profiles;
    private final ContractLogoJpaRepository   logos;

    @Override
    public CompanyBranding branding(PromoterId promoterId) {
        return profiles.findById(promoterId.value())
                .map(e -> new CompanyBranding(e.getLogoId(), ContractLayout.color(e.getAccentColor()), e.getFooterText()))
                .orElseGet(CompanyBranding::none);
    }

    @Override
    @Transactional
    public CompanyBranding save(PromoterId promoterId, CompanyBranding branding) {
        CompanyProfileEntity e = profiles.findById(promoterId.value()).orElseGet(CompanyProfileEntity::new);
        e.setPromoterId(promoterId.value());
        e.setLogoId(branding.logoId());
        e.setAccentColor(branding.accentColor());
        e.setFooterText(branding.footerText());
        e.setUpdatedAt(Instant.now());
        profiles.save(e);
        return branding;
    }

    @Override
    @Transactional
    public UUID saveLogo(PromoterId promoterId, byte[] content, String contentType) {
        UUID id = UUID.randomUUID();
        logos.save(new ContractLogoEntity(id, promoterId.value(), content, contentType, Instant.now()));
        return id;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Logo> logo(UUID logoId) {
        return logos.findById(logoId).map(e -> new Logo(e.getId(), e.getPromoterId(), e.getContent(), e.getContentType()));
    }
}
