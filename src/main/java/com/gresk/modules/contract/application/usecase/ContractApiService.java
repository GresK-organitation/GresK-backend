package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.api.ContractApi;
import com.gresk.modules.contract.api.ContractView;
import com.gresk.modules.contract.api.EventContractView;
import com.gresk.modules.contract.domain.exception.ContractNotFoundException;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.ContractStatus;
import com.gresk.modules.contract.domain.model.valueobject.ContractParty;
import com.gresk.modules.contract.domain.model.valueobject.FinancialTerms;
import com.gresk.modules.contract.domain.port.out.ContractRepositoryPort;
import com.gresk.shared.domain.id.ContractId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.UUID;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContractApiService implements ContractApi {

    /** Firmado antes que cualquier otro estado y, a igualdad, el más reciente. */
    private static final Comparator<Contract> MAIN = Comparator
            .comparing((Contract contract) -> contract.getStatus() == ContractStatus.SIGNED)
            .thenComparing(Contract::getUpdatedAt);

    private final ContractRepositoryPort contracts;

    @Override
    public Map<UUID, EventContractView> findMainByEvent(Collection<UUID> eventIds) {
        if (eventIds.isEmpty()) return Map.of();
        return contracts.findByLinkedEventIds(eventIds).stream().collect(Collectors.toMap(Contract::getLinkedEventId,
                Function.identity(), BinaryOperator.maxBy(MAIN))).entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, entry -> toView(entry.getValue())));
    }

    @Override
    public ContractView getOwned(UUID contractId, UUID promoterId) {
        Contract contract = contracts.findById(ContractId.of(contractId)).filter(found -> found.getPromoterId().value().equals(promoterId))
                .orElseThrow(() -> new ContractNotFoundException(contractId.toString()));
        FinancialTerms terms = contract.getFinancialTerms();
        ContractParty artist = contract.getPartyB();
        return new ContractView(contractId, contract.getStatus() == ContractStatus.SIGNED, contract.getLinkedEventId(), contract.getFeeAmount(),
                terms == null ? null : terms.feeCurrency(), artist == null ? new ContractView.Artist(null, null, null, true)
                : new ContractView.Artist(artist.name(), artist.taxId(), artist.country(), artist.taxResident()));
    }

    private static EventContractView toView(Contract contract) {
        FinancialTerms terms = contract.getFinancialTerms();
        return new EventContractView(contract.getId().value(), contract.getStatus().name(), contract.getFeeAmount(),
                terms == null ? null : terms.feeCurrency());
    }
}
