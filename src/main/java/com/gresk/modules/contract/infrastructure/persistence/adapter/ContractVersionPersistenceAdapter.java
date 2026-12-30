package com.gresk.modules.contract.infrastructure.persistence.adapter;

import com.gresk.modules.contract.domain.model.ContractVersion;
import com.gresk.modules.contract.domain.model.ContractVersionStatus;
import com.gresk.modules.contract.domain.port.out.ContractVersionRepository;
import com.gresk.modules.contract.infrastructure.persistence.entity.ContractVersionEntity;
import com.gresk.modules.contract.infrastructure.persistence.mapper.ContractVersionEntityMapper;
import com.gresk.modules.contract.infrastructure.persistence.repository.ContractVersionJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.ContractId;
import com.gresk.shared.infrastructure.persistence.Pages;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContractVersionPersistenceAdapter implements ContractVersionRepository {

    private static final Sort LAST_FIRST = Sort.by(Sort.Direction.DESC, "versionNumber");

    private final ContractVersionJpaRepository jpa;
    private final ContractVersionEntityMapper mapper;

    @Override
    @Transactional
    public ContractVersion save(ContractVersion version) {
        ContractVersionEntity changed = mapper.toEntity(version);
        ContractVersionEntity saved = jpa.findById(changed.getId()).orElseGet(() -> jpa.save(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<ContractVersion> findCurrent(ContractId contractId) {
        return jpa.findByContractIdAndStatus(contractId.value(), ContractVersionStatus.CURRENT).map(mapper::toDomain);
    }

    @Override
    public PageResult<ContractVersion> findPage(ContractId contractId, PageQuery page) {
        return Pages.toResult(jpa.findByContractId(contractId.value(), Pages.toPageable(page, LAST_FIRST)), page, mapper::toDomain);
    }
}
