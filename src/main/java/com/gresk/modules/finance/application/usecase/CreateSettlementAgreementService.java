package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.contract.api.ContractApi;
import com.gresk.modules.contract.api.ContractView;
import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.finance.application.command.CreateSettlementAgreementCommand;
import com.gresk.modules.finance.application.command.Currencies;
import com.gresk.modules.finance.application.port.in.CreateSettlementAgreementUseCase;
import com.gresk.modules.finance.domain.exception.LinkedContractNotEligibleException;
import com.gresk.modules.finance.domain.exception.SettlementAgreementAlreadyActiveException;
import com.gresk.modules.finance.domain.model.SettlementAgreement;
import com.gresk.modules.finance.domain.model.valueobject.SettlementArtist;
import com.gresk.modules.finance.domain.port.out.SettlementAgreementRepository;
import com.gresk.shared.domain.id.ContractId;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Money;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CreateSettlementAgreementService implements CreateSettlementAgreementUseCase {

    private final SettlementAgreementRepository agreements;
    private final ContractApi contracts;
    private final EventApi events;

    @Override
    public SettlementAgreement execute(CreateSettlementAgreementCommand command) {
        ContractView contract = contracts.getOwned(command.contractId(), command.promoterId());
        if (!contract.signed()) throw new LinkedContractNotEligibleException("El contrato tiene que estar firmado para configurar la liquidación.");
        if (contract.eventId() == null) throw new LinkedContractNotEligibleException("El contrato no está vinculado a ningún concierto.");
        ContractId contractId = ContractId.of(command.contractId());
        if (agreements.findActiveByContract(contractId).isPresent()) throw new SettlementAgreementAlreadyActiveException(command.contractId());

        String currency = Currencies.resolve(contract.currency(), events.getOwned(contract.eventId(), command.promoterId()).currency());
        Money fee = contract.fee() == null ? Money.zero(currency) : Money.of(contract.fee(), currency);
        ContractView.Artist artist = contract.artist();
        return agreements.save(SettlementAgreement.create(PromoterId.of(command.promoterId()), contractId, new EventId(contract.eventId()),
                command.terms(currency), fee, new SettlementArtist(artist.name(), artist.taxId(), artist.country(), artist.taxResident())));
    }
}
