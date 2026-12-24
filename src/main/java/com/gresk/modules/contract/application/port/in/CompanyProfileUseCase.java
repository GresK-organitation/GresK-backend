package com.gresk.modules.contract.application.port.in;

import com.gresk.modules.contract.domain.model.valueobject.ContractParty;

import java.util.Optional;
import java.util.UUID;

/** Los datos de empresa con que la promotora firma. */
public interface CompanyProfileUseCase {

    /** Vacío si no los ha rellenado. */
    Optional<ContractParty> find(UUID promoterId);

    ContractParty save(UUID promoterId, ContractParty profile);
}
