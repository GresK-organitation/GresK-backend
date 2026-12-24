package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.domain.exception.ContractNotFoundException;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.port.out.ContractRepository;
import com.gresk.shared.domain.id.ContractId;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.function.Consumer;

/** Busca y cambia los contratos de una promotora. */
@Component
@RequiredArgsConstructor
class OwnedContracts {

    private final ContractRepository contracts;

    /** Si es de otra promotora, como si no existiera. */
    Contract find(UUID contractId, UUID promoterId) {
        return contracts.findByIdAndPromoter(ContractId.of(contractId), PromoterId.of(promoterId))
                .orElseThrow(() -> new ContractNotFoundException(contractId));
    }

    Contract change(UUID contractId, UUID promoterId, Consumer<Contract> change) {
        Contract contract = find(contractId, promoterId);
        change.accept(contract);
        return contracts.save(contract);
    }
}
