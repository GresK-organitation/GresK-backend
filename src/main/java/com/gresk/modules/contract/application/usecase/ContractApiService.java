package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.api.ContractApi;
import com.gresk.modules.contract.api.ContractView;
import com.gresk.modules.contract.api.EventContractView;
import com.gresk.modules.contract.application.port.in.SignedPdfUseCase;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.ContractStatus;
import com.gresk.modules.contract.domain.model.valueobject.ContractParty;
import com.gresk.modules.contract.domain.model.valueobject.FinancialTerms;
import com.gresk.modules.contract.domain.port.out.ContractRepository;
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

    private final ContractRepository contracts;
    private final OwnedContracts ownedContracts;
    private final SignedPdfUseCase signedPdf;

    @Override
    public Map<UUID, EventContractView> findMainByEvent(Collection<UUID> eventIds) {
        if (eventIds.isEmpty()) return Map.of();
        return contracts.findByLinkedEvents(eventIds).stream()
                .collect(Collectors.toMap(contract -> contract.getLinks().eventId(), Function.identity(), BinaryOperator.maxBy(MAIN)))
                .entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entry -> toView(entry.getValue())));
    }

    @Override
    public ContractView getOwned(UUID contractId, UUID promoterId) {
        Contract contract = ownedContracts.find(contractId, promoterId);
        ContractParty artist = contract.getTerms().partyB();
        return new ContractView(contractId, contract.getStatus() == ContractStatus.SIGNED, contract.getLinks().eventId(),
                contract.getTerms().feeAmount(), currency(contract),
                artist == null ? new ContractView.Artist(null, null, null, true)
                        : new ContractView.Artist(artist.name(), artist.taxId(), artist.country(), artist.taxResident()));
    }

    @Override
    public String getSignedPdfUrl(UUID contractId, UUID promoterId) {
        return signedPdf.downloadUrl(contractId, promoterId);
    }

    private static EventContractView toView(Contract contract) {
        return new EventContractView(contract.getId().value(), contract.getStatus().name(), contract.getTerms().feeAmount(), currency(contract));
    }

    private static String currency(Contract contract) {
        FinancialTerms terms = contract.getTerms().financial();
        return terms == null ? null : terms.feeCurrency();
    }
}
