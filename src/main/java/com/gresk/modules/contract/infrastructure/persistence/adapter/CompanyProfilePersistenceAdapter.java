package com.gresk.modules.contract.infrastructure.persistence.adapter;

import com.gresk.modules.contract.domain.model.valueobject.CompanyBranding;
import com.gresk.modules.contract.domain.model.valueobject.ContractParty;
import com.gresk.modules.contract.domain.port.out.CompanyProfileRepository;
import com.gresk.modules.contract.infrastructure.persistence.entity.CompanyProfileEntity;
import com.gresk.modules.contract.infrastructure.persistence.repository.CompanyProfileJpaRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.function.Consumer;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CompanyProfilePersistenceAdapter implements CompanyProfileRepository {

    private final CompanyProfileJpaRepository jpa;

    @Override
    public Optional<ContractParty> findProfile(PromoterId promoterId) {
        return jpa.findById(promoterId.value()).map(entity -> new ContractParty(entity.getName(), entity.getTaxId(), entity.getAddress(),
                entity.getSignatoryName(), entity.getSignatoryRole(), entity.getEmail(), entity.getCountry(), entity.isTaxResident()));
    }

    @Override
    @Transactional
    public void saveProfile(PromoterId promoterId, ContractParty profile) {
        change(promoterId, entity -> entity.updateProfile(profile));
    }

    @Override
    public CompanyBranding findBranding(PromoterId promoterId) {
        return jpa.findById(promoterId.value())
                .map(entity -> new CompanyBranding(entity.getLogoId(), entity.getAccentColor(), entity.getFooterText()))
                .orElseGet(CompanyBranding::none);
    }

    @Override
    @Transactional
    public void saveBranding(PromoterId promoterId, CompanyBranding branding) {
        change(promoterId, entity -> entity.updateBranding(branding));
    }

    private void change(PromoterId promoterId, Consumer<CompanyProfileEntity> change) {
        CompanyProfileEntity entity = jpa.findById(promoterId.value()).orElseGet(() -> new CompanyProfileEntity(promoterId.value()));
        change.accept(entity);
        jpa.save(entity);
    }
}
