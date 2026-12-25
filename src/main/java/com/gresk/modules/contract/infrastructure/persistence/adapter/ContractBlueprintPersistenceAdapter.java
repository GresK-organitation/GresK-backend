package com.gresk.modules.contract.infrastructure.persistence.adapter;

import com.gresk.modules.contract.domain.model.BlueprintId;
import com.gresk.modules.contract.domain.model.ContractBlueprint;
import com.gresk.modules.contract.domain.port.out.ContractBlueprintRepository;
import com.gresk.modules.contract.infrastructure.persistence.entity.ContractBlueprintEntity;
import com.gresk.modules.contract.infrastructure.persistence.mapper.ContractBlueprintEntityMapper;
import com.gresk.modules.contract.infrastructure.persistence.repository.ContractBlueprintJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.infrastructure.persistence.Pages;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContractBlueprintPersistenceAdapter implements ContractBlueprintRepository {

    private final ContractBlueprintJpaRepository jpa;
    private final ContractBlueprintEntityMapper mapper;

    @Override
    @Transactional
    public ContractBlueprint save(ContractBlueprint blueprint) {
        ContractBlueprintEntity changed = mapper.toEntity(blueprint);
        ContractBlueprintEntity saved = jpa.findById(changed.getId()).orElseGet(() -> jpa.save(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    @Transactional
    public void delete(ContractBlueprint blueprint) {
        jpa.deleteById(blueprint.getId().value());
    }

    @Override
    public Optional<ContractBlueprint> findVisible(BlueprintId id, PromoterId promoterId) {
        return jpa.findVisible(id.value(), promoterId.value()).map(mapper::toDomain);
    }

    @Override
    public PageResult<ContractBlueprint> findPage(PromoterId promoterId, PageQuery page) {
        return Pages.toResult(jpa.findPage(promoterId.value(), Pages.toPageable(page, Sort.unsorted())), page, mapper::toDomain);
    }
}
