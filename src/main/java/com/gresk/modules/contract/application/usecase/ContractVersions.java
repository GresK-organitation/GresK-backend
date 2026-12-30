package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.ContractVersion;
import com.gresk.modules.contract.domain.port.out.ContractVersionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Guarda versiones de un contrato. Participa en la transacción de quien llama. */
@Component
@RequiredArgsConstructor
class ContractVersions {

    private final ContractVersionRepository versions;

    /** Cómo está el contrato ahora. Quien llama tiene que guardar después el contrato, que lleva la cuenta. */
    ContractVersion save(Contract contract, String changeSummary) {
        versions.findCurrent(contract.getId()).ifPresent(current -> {
            current.supersede();
            versions.save(current);
        });
        return versions.save(contract.saveVersion(changeSummary, contract.getPromoterId().toString()));
    }
}
