package com.gresk.modules.contract.infrastructure.persistence.adapter;

import com.gresk.modules.contract.domain.model.valueobject.ContractParty;
import com.gresk.modules.contract.domain.port.out.CompanyProfileRepositoryPort;
import com.gresk.modules.contract.infrastructure.persistence.entity.CompanyProfileEntity;
import com.gresk.modules.contract.infrastructure.persistence.repository.CompanyProfileJpaRepository;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class JpaCompanyProfileRepositoryAdapter implements CompanyProfileRepositoryPort {

    private final CompanyProfileJpaRepository repo;

    @Override
    public Optional<ContractParty> find(PromoterId promoterId) {
        return repo.findById(promoterId.value()).map(e -> new ContractParty(e.getName(), e.getTaxId(), e.getAddress(),
                e.getSignatoryName(), e.getSignatoryRole(), e.getEmail(), e.getCountry(), e.isTaxResident()));
    }

    @Override
    @Transactional
    public ContractParty save(PromoterId promoterId, ContractParty profile) {
        CompanyProfileEntity e = repo.findById(promoterId.value()).orElseGet(CompanyProfileEntity::new);
        e.setPromoterId(promoterId.value());
        e.setName(profile.name());
        e.setTaxId(profile.taxId());
        e.setAddress(profile.address());
        e.setSignatoryName(profile.signatoryName());
        e.setSignatoryRole(profile.signatoryRole());
        e.setEmail(profile.email());
        e.setCountry(profile.country());
        e.setTaxResident(profile.taxResident());
        e.setUpdatedAt(Instant.now());
        repo.save(e);
        return profile;
    }
}
