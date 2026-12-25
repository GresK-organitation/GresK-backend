package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.api.event.ContractSignedEvent;
import com.gresk.modules.contract.application.port.in.SignContractUseCase;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.valueobject.AuditAction;
import com.gresk.modules.contract.domain.model.valueobject.ContractTerms;
import com.gresk.modules.contract.domain.service.ContractHistory;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class SignContractService implements SignContractUseCase {

    private final OwnedContracts ownedContracts;
    private final ContractHistory history;
    private final ApplicationEventPublisher events;

    @Override
    public Contract execute(UUID contractId, UUID promoterId) {
        Contract signed = ownedContracts.change(contractId, promoterId, Contract::sign);
        history.record(signed, AuditAction.SIGNED);
        events.publishEvent(event(signed));
        return signed;
    }

    private static ContractSignedEvent event(Contract signed) {
        ContractTerms terms = signed.getTerms();
        return new ContractSignedEvent(signed.getId().value(), signed.getPromoterId().value(), signed.getType().name(),
                signed.getLinks().eventId(), signed.getReferenceNumber(), terms.counterpartyName(), terms.feeAmount(),
                terms.financial() == null ? null : terms.financial().feeCurrency());
    }
}
