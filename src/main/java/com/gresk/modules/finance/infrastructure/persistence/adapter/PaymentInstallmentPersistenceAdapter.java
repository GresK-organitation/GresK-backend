package com.gresk.modules.finance.infrastructure.persistence.adapter;

import com.gresk.modules.finance.domain.model.PaymentInstallment;
import com.gresk.modules.finance.domain.model.PaymentInstallmentId;
import com.gresk.modules.finance.domain.model.SettlementId;
import com.gresk.modules.finance.domain.port.out.PaymentInstallmentRepository;
import com.gresk.modules.finance.infrastructure.persistence.entity.PaymentInstallmentEntity;
import com.gresk.modules.finance.infrastructure.persistence.mapper.PaymentInstallmentEntityMapper;
import com.gresk.modules.finance.infrastructure.persistence.repository.PaymentInstallmentJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.ContractId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.infrastructure.persistence.Pages;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaymentInstallmentPersistenceAdapter implements PaymentInstallmentRepository {

    private final PaymentInstallmentJpaRepository jpa;
    private final PaymentInstallmentEntityMapper mapper;

    @Override
    @Transactional
    public PaymentInstallment save(PaymentInstallment installment) {
        PaymentInstallmentEntity changed = mapper.toEntity(installment);
        PaymentInstallmentEntity saved = jpa.findById(changed.getId()).orElseGet(() -> jpa.save(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<PaymentInstallment> findByIdAndPromoterId(PaymentInstallmentId id, PromoterId promoterId) {
        return jpa.findByIdAndPromoterId(id.value(), promoterId.value()).map(mapper::toDomain);
    }

    @Override
    public PageResult<PaymentInstallment> findByContract(ContractId contractId, PromoterId promoterId, PageQuery page) {
        return Pages.toResult(jpa.findByContractIdAndPromoterId(contractId.value(), promoterId.value(), Pages.toPageable(page, Sort.by("dueDate", "id"))),
                page, mapper::toDomain);
    }

    @Override
    public List<PaymentInstallment> findByContract(ContractId contractId) {
        return jpa.findByContractIdOrderByDueDateAscIdAsc(contractId.value()).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<PaymentInstallment> findBySettlement(SettlementId settlementId) {
        return jpa.findBySettlementId(settlementId.value()).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<PaymentInstallment> findReplacedBy(SettlementId settlementId) {
        return jpa.findByReplacedBySettlementId(settlementId.value()).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<PaymentInstallment> findByContracts(Collection<ContractId> contractIds, PromoterId promoterId) {
        return jpa.findByContractIdInAndPromoterIdOrderByDueDateAscIdAsc(contractIds.stream().map(ContractId::value).toList(), promoterId.value())
                .stream().map(mapper::toDomain).toList();
    }
}
