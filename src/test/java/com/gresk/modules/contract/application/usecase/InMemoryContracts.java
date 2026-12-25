package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.ContractStatus;
import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.modules.contract.domain.model.valueobject.Counterparty;
import com.gresk.modules.contract.domain.port.out.ContractRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.ContractId;
import com.gresk.shared.domain.id.PromoterId;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

class InMemoryContracts implements ContractRepository {

    private final Map<ContractId, Contract> contracts = new LinkedHashMap<>();

    static <T> PageResult<T> page(List<T> found, PageQuery page) {
        return new PageResult<>(found.stream().skip(page.offset()).limit(page.size()).toList(), page, found.size());
    }

    int count() {
        return contracts.size();
    }

    @Override
    public Contract save(Contract contract) {
        contracts.put(contract.getId(), contract);
        return contract;
    }

    @Override
    public Optional<Contract> findByIdAndPromoter(ContractId id, PromoterId promoterId) {
        return Optional.ofNullable(contracts.get(id)).filter(contract -> contract.getPromoterId().equals(promoterId));
    }

    @Override
    public Optional<Contract> findByShareToken(String token) {
        return contracts.values().stream().filter(contract -> token.equals(contract.getShareToken())).findFirst();
    }

    @Override
    public PageResult<Contract> findPage(PromoterId promoterId, ContractStatus status, ContractType type, PageQuery page) {
        return page(contracts.values().stream().filter(contract -> contract.getPromoterId().equals(promoterId))
                .filter(contract -> status == null || contract.getStatus() == status)
                .filter(contract -> type == null || contract.getType() == type).toList(), page);
    }

    @Override
    public PageResult<Counterparty> findCounterparties(PromoterId promoterId, PageQuery page) {
        return page(contracts.values().stream().filter(contract -> contract.getPromoterId().equals(promoterId))
                .map(contract -> new Counterparty(contract.getLinks().artistId(), contract.getTerms().partyB())).toList(), page);
    }

    @Override
    public List<Contract> findByLinkedEvents(Collection<UUID> eventIds) {
        return contracts.values().stream().filter(contract -> contract.getLinks().eventId() != null && eventIds.contains(contract.getLinks().eventId())).toList();
    }

    @Override
    public int findLastNumber(PromoterId promoterId, int year) {
        return contracts.values().stream().filter(contract -> contract.getPromoterId().equals(promoterId)).map(Contract::getReferenceNumber)
                .filter(number -> number.startsWith("GRK-" + year)).mapToInt(number -> Integer.parseInt(number.substring(9))).max().orElse(0);
    }
}
