package com.gresk.modules.contract.domain.port.out;

import com.gresk.modules.contract.domain.model.valueobject.ContractParty;
import com.gresk.shared.domain.id.PromoterId;

import java.util.Optional;

/** Los datos de la promotora como parte de un contrato. */
public interface CompanyProfileRepositoryPort {
    Optional<ContractParty> find(PromoterId promoterId);
    ContractParty save(PromoterId promoterId, ContractParty profile);
}
