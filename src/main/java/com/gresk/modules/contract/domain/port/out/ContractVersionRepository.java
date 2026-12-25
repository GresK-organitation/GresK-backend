package com.gresk.modules.contract.domain.port.out;

import com.gresk.modules.contract.domain.model.ContractVersion;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.ContractId;

import java.util.Optional;

public interface ContractVersionRepository {

    ContractVersion save(ContractVersion version);

    /** La última guardada; vacío si no hay ninguna. */
    Optional<ContractVersion> findCurrent(ContractId contractId);

    /** La última primero. */
    PageResult<ContractVersion> findPage(ContractId contractId, PageQuery page);
}
