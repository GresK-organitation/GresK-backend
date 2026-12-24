package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.api.CompanyProfileApi;
import com.gresk.modules.contract.api.CompanyProfileView;
import com.gresk.modules.contract.domain.port.out.CompanyProfileRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class CompanyProfileApiService implements CompanyProfileApi {

    private final CompanyProfileRepository companies;

    @Override
    public Optional<CompanyProfileView> find(UUID promoterId) {
        return companies.findProfile(PromoterId.of(promoterId))
                .map(party -> new CompanyProfileView(party.name(), party.taxId(), party.address(), party.country(), party.email()));
    }
}
