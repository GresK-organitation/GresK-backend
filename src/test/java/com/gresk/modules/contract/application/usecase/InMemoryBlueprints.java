package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.domain.model.BlueprintId;
import com.gresk.modules.contract.domain.model.ContractBlueprint;
import com.gresk.modules.contract.domain.port.out.ContractBlueprintRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

class InMemoryBlueprints implements ContractBlueprintRepository {

    private final Map<BlueprintId, ContractBlueprint> blueprints = new LinkedHashMap<>();

    @Override
    public ContractBlueprint save(ContractBlueprint blueprint) {
        blueprints.put(blueprint.getId(), blueprint);
        return blueprint;
    }

    @Override
    public void delete(ContractBlueprint blueprint) {
        blueprints.remove(blueprint.getId());
    }

    @Override
    public Optional<ContractBlueprint> findVisible(BlueprintId id, PromoterId promoterId) {
        return Optional.ofNullable(blueprints.get(id)).filter(blueprint -> isVisible(blueprint, promoterId));
    }

    @Override
    public PageResult<ContractBlueprint> findPage(PromoterId promoterId, PageQuery page) {
        return InMemoryContracts.page(blueprints.values().stream().filter(blueprint -> isVisible(blueprint, promoterId)).toList(), page);
    }

    private static boolean isVisible(ContractBlueprint blueprint, PromoterId promoterId) {
        return blueprint.isSystem() || blueprint.getPromoterId().equals(promoterId);
    }
}
