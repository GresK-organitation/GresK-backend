package com.gresk.modules.contract.application.port.in;

import com.gresk.modules.contract.domain.model.ClauseTemplate;
import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

public interface ListClauseTemplatesUseCase {

    /**
     * Las cláusulas propias y, si se pide un tipo de contrato, antes las de sistema.
     *
     * @param type {@code null} para ver solo las propias, de cualquier tipo
     */
    PageResult<ClauseTemplate> execute(UUID promoterId, ContractType type, PageQuery page);
}
