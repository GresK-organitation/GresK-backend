package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.domain.exception.ContractNotFoundException;
import com.gresk.modules.contract.domain.exception.ContractNotOwnedException;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.ContractId;
import com.gresk.modules.contract.domain.model.ContractVersion;
import com.gresk.modules.contract.domain.model.valueobject.AuditAction;
import com.gresk.modules.contract.domain.port.out.ContractRepositoryPort;
import com.gresk.modules.contract.domain.port.out.ContractVersionRepositoryPort;
import com.gresk.modules.contract.domain.service.ContractHistory;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Devuelve a borrador un contrato enviado, guardando antes cómo estaba. */
@Service
@RequiredArgsConstructor
@Transactional
public class ReopenContractUseCase {

    private final ContractRepositoryPort        contractRepository;
    private final ContractVersionRepositoryPort versionRepository;
    private final ContractHistory               history;

    public Contract execute(String contractId, String promoterId) {
        Contract contract = contractRepository.findById(ContractId.of(contractId))
                .orElseThrow(() -> new ContractNotFoundException(contractId));
        if (!contract.getPromoterId().equals(PromoterId.of(promoterId))) {
            throw new ContractNotOwnedException();
        }
        versionRepository.findCurrent(contract.getId()).ifPresent(v -> {
            v.markSuperseded();
            versionRepository.save(v);
        });
        versionRepository.save(ContractVersion.snapshot(contract, "Enviado, antes de volver a borrador", promoterId));
        contract.advanceVersion();
        contract.reopen();
        history.record(contract, AuditAction.REOPENED, promoterId);
        return contractRepository.save(contract);
    }
}
