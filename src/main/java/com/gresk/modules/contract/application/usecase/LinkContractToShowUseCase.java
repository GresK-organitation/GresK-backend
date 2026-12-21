package com.gresk.modules.contract.application.usecase;

import com.gresk.shared.domain.exception.BusinessRuleException;
import com.gresk.modules.contract.domain.exception.ContractNotFoundException;
import com.gresk.modules.contract.domain.exception.ContractNotOwnedException;
import com.gresk.modules.contract.domain.exception.ContractShowNotOwnedException;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.ContractId;
import com.gresk.modules.contract.domain.port.out.ContractRepositoryPort;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.shared.domain.port.out.ShowEventLookupPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/** Vincula un contrato a una producción de la promotora o lo marca como "general" (sin producción). */
@Service
@RequiredArgsConstructor
@Transactional
public class LinkContractToShowUseCase {

    private final ContractRepositoryPort contractRepository;
    private final ShowEventLookupPort    lookup;

    public Contract execute(String contractId, String promoterId, UUID showId, boolean general) {
        if ((showId != null) == general) {
            throw new BusinessRuleException("INVALID_LINK_REQUEST", "Indica exactamente una opción: showId o general=true");
        }
        Contract contract = contractRepository.findById(ContractId.of(contractId))
                .orElseThrow(() -> new ContractNotFoundException(contractId));
        if (!contract.getPromoterId().equals(PromoterId.of(promoterId))) {
            throw new ContractNotOwnedException();
        }

        if (general) {
            contract.markGeneral();
        } else {
            var show = lookup.findShow(showId, UUID.fromString(promoterId))
                    .orElseThrow(() -> new ContractShowNotOwnedException(showId));
            contract.linkToShow(show.showId(), show.linkedEventId());
        }
        return contractRepository.save(contract);
    }
}
