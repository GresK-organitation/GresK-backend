package com.gresk.modules.contract.infrastructure.persistence.adapter;

import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.ContractStatus;
import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.modules.contract.domain.model.valueobject.Counterparty;
import com.gresk.modules.contract.domain.port.out.ContractRepository;
import com.gresk.modules.contract.infrastructure.persistence.entity.ContractEntity;
import com.gresk.modules.contract.infrastructure.persistence.mapper.ContractEntityMapper;
import com.gresk.modules.contract.infrastructure.persistence.repository.ContractJpaRepository;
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
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContractPersistenceAdapter implements ContractRepository {

    private static final Sort LAST_UPDATED_FIRST = Sort.by(Sort.Direction.DESC, "updatedAt", "id");

    private final ContractJpaRepository jpa;
    private final ContractEntityMapper mapper;

    @Override
    @Transactional
    public Contract save(Contract contract) {
        ContractEntity changed = mapper.toEntity(contract);
        ContractEntity saved = jpa.findById(changed.getId()).orElseGet(() -> jpa.save(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Contract> findByIdAndPromoter(ContractId id, PromoterId promoterId) {
        return jpa.findByIdAndPromoterId(id.value(), promoterId.value()).map(mapper::toDomain);
    }

    @Override
    public Optional<Contract> findByShareToken(String token) {
        return jpa.findByShareToken(token).map(mapper::toDomain);
    }

    @Override
    public PageResult<Contract> findPage(PromoterId promoterId, ContractStatus status, ContractType type, PageQuery page) {
        return Pages.toResult(jpa.findPage(promoterId.value(), status, type, Pages.toPageable(page, LAST_UPDATED_FIRST)), page, mapper::toDomain);
    }

    @Override
    public PageResult<Counterparty> findCounterparties(PromoterId promoterId, PageQuery page) {
        return Pages.toResult(jpa.findLatestByCounterparty(promoterId.value(), Pages.toPageable(page, Sort.unsorted())), page, entity -> {
            Contract latest = mapper.toDomain(entity);
            return new Counterparty(latest.getLinks().artistId(), latest.getTerms().partyB());
        });
    }

    @Override
    public List<Contract> findByLinkedEvents(Collection<UUID> eventIds) {
        return jpa.findByLinkedEventIdIn(eventIds).stream().map(mapper::toDomain).toList();
    }

    @Override
    public int findLastNumber(PromoterId promoterId, int year) {
        return jpa.findLastNumber(promoterId.value(), "^GRK-" + year + "-([0-9]{1,9})$");
    }
}
