package com.gresk.modules.contract.application.port.in;

import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.ContractStatus;
import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

public interface ListContractsUseCase {

    /**
     * El último actualizado primero.
     *
     * @param status {@code null} para cualquiera
     * @param type   {@code null} para cualquiera
     */
    PageResult<Contract> execute(UUID promoterId, ContractStatus status, ContractType type, PageQuery page);
}
