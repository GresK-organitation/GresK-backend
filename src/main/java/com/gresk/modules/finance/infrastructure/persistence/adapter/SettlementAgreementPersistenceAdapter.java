package com.gresk.modules.finance.infrastructure.persistence.adapter;

import com.gresk.modules.finance.domain.exception.SettlementAgreementAlreadyActiveException;
import com.gresk.modules.finance.domain.model.SettlementAgreement;
import com.gresk.modules.finance.domain.model.SettlementAgreementId;
import com.gresk.modules.finance.domain.model.SettlementAgreementStatus;
import com.gresk.modules.finance.domain.port.out.SettlementAgreementRepository;
import com.gresk.modules.finance.infrastructure.persistence.entity.SettlementAgreementEntity;
import com.gresk.modules.finance.infrastructure.persistence.mapper.SettlementAgreementEntityMapper;
import com.gresk.modules.finance.infrastructure.persistence.repository.SettlementAgreementJpaRepository;
import com.gresk.shared.domain.id.ContractId;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SettlementAgreementPersistenceAdapter implements SettlementAgreementRepository {

    private final SettlementAgreementJpaRepository jpa;
    private final SettlementAgreementEntityMapper mapper;

    @Override
    @Transactional
    public SettlementAgreement save(SettlementAgreement agreement) {
        SettlementAgreementEntity changed = mapper.toEntity(agreement);
        SettlementAgreementEntity saved = jpa.findById(changed.getId()).orElseGet(() -> insert(changed));
        if (saved != changed) {
            saved.update(changed);
            jpa.flush(); // al corregir una liquidación, el anulado tiene que dejar sitio al nuevo antes de insertarlo
        }
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<SettlementAgreement> findByIdAndPromoterId(SettlementAgreementId id, PromoterId promoterId) {
        return jpa.findByIdAndPromoterId(id.value(), promoterId.value()).map(mapper::toDomain);
    }

    @Override
    public Optional<SettlementAgreement> findActiveByContract(ContractId contractId) {
        return jpa.findByContractIdAndStatus(contractId.value(), SettlementAgreementStatus.ACTIVE).map(mapper::toDomain);
    }

    @Override
    public Map<SettlementAgreementId, SettlementAgreement> findAll(Collection<SettlementAgreementId> ids) {
        return jpa.findAllById(ids.stream().map(SettlementAgreementId::value).distinct().toList()).stream().map(mapper::toDomain)
                .collect(Collectors.toMap(SettlementAgreement::getId, Function.identity()));
    }

    /** Dos acuerdos a la vez para el mismo contrato: el segundo choca con el índice único. */
    private SettlementAgreementEntity insert(SettlementAgreementEntity created) {
        try {
            return jpa.saveAndFlush(created);
        } catch (DataIntegrityViolationException e) {
            throw new SettlementAgreementAlreadyActiveException(created.getContractId());
        }
    }
}
