package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.domain.model.ContractVersion;
import com.gresk.modules.contract.domain.model.ContractVersionId;
import com.gresk.modules.contract.domain.model.ContractVersionStatus;
import com.gresk.modules.contract.domain.port.out.ContractVersionRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.ContractId;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

class InMemoryVersions implements ContractVersionRepository {

    private final Map<ContractVersionId, ContractVersion> versions = new LinkedHashMap<>();

    @Override
    public ContractVersion save(ContractVersion version) {
        versions.put(version.getId(), version);
        return version;
    }

    @Override
    public Optional<ContractVersion> findCurrent(ContractId contractId) {
        return versions.values().stream()
                .filter(version -> version.getContractId().equals(contractId) && version.getStatus() == ContractVersionStatus.CURRENT).findFirst();
    }

    @Override
    public PageResult<ContractVersion> findPage(ContractId contractId, PageQuery page) {
        return InMemoryContracts.page(versions.values().stream().filter(version -> version.getContractId().equals(contractId)).toList().reversed(), page);
    }
}
