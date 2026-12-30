package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.application.port.in.SaveContractVersionUseCase;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.ContractVersion;
import com.gresk.modules.contract.domain.model.valueobject.AuditAction;
import com.gresk.modules.contract.domain.port.out.ContractRepository;
import com.gresk.modules.contract.domain.service.ContractHistory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class SaveContractVersionService implements SaveContractVersionUseCase {

    private final OwnedContracts ownedContracts;
    private final ContractRepository contracts;
    private final ContractVersions versions;
    private final ContractHistory history;

    @Override
    public ContractVersion execute(UUID contractId, UUID promoterId, String changeSummary) {
        Contract contract = ownedContracts.find(contractId, promoterId);
        ContractVersion saved = versions.save(contract, changeSummary);
        contracts.save(contract);
        history.record(contract, AuditAction.VERSION_CREATED, Map.of("versionNumber", String.valueOf(saved.getVersionNumber())));
        return saved;
    }
}
