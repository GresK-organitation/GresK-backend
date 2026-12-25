package com.gresk.modules.finance.infrastructure.persistence.adapter;

import com.gresk.modules.finance.domain.model.Settlement;
import com.gresk.modules.finance.domain.model.SettlementAgreementId;
import com.gresk.modules.finance.domain.model.SettlementId;
import com.gresk.modules.finance.domain.model.SettlementStatus;
import com.gresk.modules.finance.domain.port.out.SettlementRepository;
import com.gresk.modules.finance.infrastructure.persistence.entity.SettlementEntity;
import com.gresk.modules.finance.infrastructure.persistence.mapper.SettlementEntityMapper;
import com.gresk.modules.finance.infrastructure.persistence.repository.SettlementJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.ContractId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.infrastructure.persistence.Pages;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SettlementPersistenceAdapter implements SettlementRepository {

    private final SettlementJpaRepository jpa;
    private final SettlementEntityMapper mapper;
    private final EntityManager entityManager;

    @Override
    @Transactional
    public Settlement save(Settlement settlement) {
        SettlementEntity changed = mapper.toEntity(settlement);
        SettlementEntity saved = jpa.findById(changed.getId()).orElseGet(() -> jpa.save(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Settlement> findByIdAndPromoterId(SettlementId id, PromoterId promoterId) {
        return jpa.findByIdAndPromoterId(id.value(), promoterId.value()).map(mapper::toDomain);
    }

    /** Vuelve a leer la fila: si ya estaba cargada en esta transacción, podría haber cambiado mientras se esperaba el bloqueo. */
    @Override
    @Transactional
    public Optional<Settlement> lock(SettlementId id) {
        return jpa.findById(id.value()).map(settlement -> {
            entityManager.refresh(settlement, LockModeType.PESSIMISTIC_WRITE);
            return mapper.toDomain(settlement);
        });
    }

    @Override
    public Optional<Settlement> findCurrent(SettlementAgreementId agreementId) {
        return jpa.findFirstByAgreementIdAndStatusNotOrderByCalculatedAtDesc(agreementId.value(), SettlementStatus.VOIDED).map(mapper::toDomain);
    }

    @Override
    public Map<ContractId, Settlement> findCurrentByContracts(Collection<ContractId> contractIds, PromoterId promoterId) {
        return jpa.findCurrentByContracts(contractIds.stream().map(ContractId::value).toList(), promoterId.value()).stream()
                .collect(Collectors.toMap(row -> ContractId.of(row.getContractId()), row -> mapper.toDomain(row.getSettlement()),
                        (latest, older) -> latest));
    }

    @Override
    public PageResult<Settlement> findByPromoter(PromoterId promoterId, PageQuery page) {
        Sort newestFirst = Sort.by(Sort.Order.desc("calculatedAt"), Sort.Order.asc("id"));
        return Pages.toResult(jpa.findByPromoterId(promoterId.value(), Pages.toPageable(page, newestFirst)), page, mapper::toDomain);
    }
}
