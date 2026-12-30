package com.gresk.modules.contract.domain.port.out;

import com.gresk.modules.contract.domain.model.BlueprintId;
import com.gresk.modules.contract.domain.model.ContractBlueprint;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;

import java.util.Optional;

public interface ContractBlueprintRepository {

    ContractBlueprint save(ContractBlueprint blueprint);

    void delete(ContractBlueprint blueprint);

    /** La de sistema o la propia con ese id. Vacío si no existe o es de otra promotora. */
    Optional<ContractBlueprint> findVisible(BlueprintId id, PromoterId promoterId);

    /** Las de sistema primero y, después, las propias por nombre. */
    PageResult<ContractBlueprint> findPage(PromoterId promoterId, PageQuery page);
}
