package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.domain.model.valueobject.CompanyBranding;
import com.gresk.modules.contract.domain.model.valueobject.ContractParty;
import com.gresk.modules.contract.domain.model.valueobject.Logo;
import com.gresk.modules.contract.domain.port.out.CompanyProfileRepository;
import com.gresk.modules.contract.domain.port.out.LogoRepository;
import com.gresk.shared.domain.id.PromoterId;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Los datos de empresa y los logos. */
class InMemoryCompanies implements CompanyProfileRepository, LogoRepository {

    private final Map<PromoterId, ContractParty> profiles = new HashMap<>();
    private final Map<PromoterId, CompanyBranding> brandings = new HashMap<>();
    private final Map<UUID, Logo> logos = new HashMap<>();

    @Override
    public Optional<ContractParty> findProfile(PromoterId promoterId) {
        return Optional.ofNullable(profiles.get(promoterId));
    }

    @Override
    public void saveProfile(PromoterId promoterId, ContractParty profile) {
        profiles.put(promoterId, profile);
    }

    @Override
    public CompanyBranding findBranding(PromoterId promoterId) {
        return brandings.getOrDefault(promoterId, CompanyBranding.none());
    }

    @Override
    public void saveBranding(PromoterId promoterId, CompanyBranding branding) {
        brandings.put(promoterId, branding);
    }

    @Override
    public void save(Logo logo) {
        logos.put(logo.id(), logo);
    }

    @Override
    public Optional<Logo> findById(UUID logoId) {
        return Optional.ofNullable(logos.get(logoId));
    }
}
