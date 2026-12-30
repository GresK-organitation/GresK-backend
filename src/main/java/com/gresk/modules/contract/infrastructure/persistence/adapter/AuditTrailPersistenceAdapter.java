package com.gresk.modules.contract.infrastructure.persistence.adapter;

import com.gresk.modules.contract.domain.model.AuditTrailEntry;
import com.gresk.modules.contract.domain.port.out.AuditTrailRepository;
import com.gresk.modules.contract.infrastructure.persistence.mapper.AuditTrailEntityMapper;
import com.gresk.modules.contract.infrastructure.persistence.repository.AuditTrailJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.ContractId;
import com.gresk.shared.infrastructure.persistence.Pages;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuditTrailPersistenceAdapter implements AuditTrailRepository {

    private static final Sort LAST_FIRST = Sort.by(Sort.Direction.DESC, "occurredAt", "id");

    private final EntityManager entityManager;
    private final AuditTrailJpaRepository jpa;
    private final AuditTrailEntityMapper mapper;

    /** {@code persist} y no {@code save}: nunca puede acabar en un cambio de una línea que ya existe. */
    @Override
    @Transactional
    public void append(AuditTrailEntry entry) {
        entityManager.persist(mapper.toEntity(entry));
    }

    @Override
    public PageResult<AuditTrailEntry> findPage(ContractId contractId, PageQuery page) {
        return Pages.toResult(jpa.findByContractId(contractId.value(), Pages.toPageable(page, LAST_FIRST)), page, mapper::toDomain);
    }
}
