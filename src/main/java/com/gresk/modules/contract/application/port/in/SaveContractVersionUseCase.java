package com.gresk.modules.contract.application.port.in;

import com.gresk.modules.contract.domain.model.ContractVersion;

import java.util.UUID;

public interface SaveContractVersionUseCase {

    /** @param changeSummary qué ha cambiado, o {@code null} */
    ContractVersion execute(UUID contractId, UUID promoterId, String changeSummary);
}
