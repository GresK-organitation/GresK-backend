package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.application.port.in.CompanyProfileUseCase;
import com.gresk.modules.contract.domain.model.valueobject.ContractParty;
import com.gresk.modules.contract.domain.port.out.CompanyProfileRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CompanyProfileService implements CompanyProfileUseCase {

    private final CompanyProfileRepository companies;

    @Override
    @Transactional(readOnly = true)
    public Optional<ContractParty> find(UUID promoterId) {
        return companies.findProfile(PromoterId.of(promoterId));
    }

    @Override
    public ContractParty save(UUID promoterId, ContractParty profile) {
        companies.saveProfile(PromoterId.of(promoterId), profile);
        return profile;
    }
}
