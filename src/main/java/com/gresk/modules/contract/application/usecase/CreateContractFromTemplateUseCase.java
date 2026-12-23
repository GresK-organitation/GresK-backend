package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.domain.service.ContractLinkGuard;
import com.gresk.modules.contract.application.command.CreateContractFromTemplateCommand;
import com.gresk.modules.contract.domain.exception.ContractEventNotOwnedException;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.valueobject.ContractParty;
import com.gresk.modules.contract.domain.port.out.ContractRepositoryPort;
import com.gresk.modules.contract.domain.service.ContractTemplateFactory;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.show.api.ShowApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;

@Service
@RequiredArgsConstructor
@Transactional
public class CreateContractFromTemplateUseCase {

    private final ContractRepositoryPort contractRepository;
    private final ContractTemplateFactory templateFactory;
    private final EventApi events;
    private final ShowApi shows;
    private final ContractLinkGuard linkGuard;

    public Contract execute(CreateContractFromTemplateCommand cmd) {
        PromoterId promoterId = PromoterId.of(cmd.promoterId());
        if (cmd.linkedEventId() != null && !events.isOwnedBy(cmd.linkedEventId(), promoterId.value())) {
            throw new ContractEventNotOwnedException(cmd.linkedEventId());
        }
        linkGuard.requireOwnArtist(cmd.linkedArtistId(), promoterId.value());
        String referenceNumber = generateReferenceNumber(promoterId);

        ContractParty partyA = new ContractParty(
                cmd.partyAName(), cmd.partyATaxId(), cmd.partyAAddress(),
                cmd.partyASignatoryName(), cmd.partyASignatoryRole(), cmd.partyAEmail(),
                cmd.partyACountry(), cmd.partyATaxResident() == null || cmd.partyATaxResident());

        Contract contract = templateFactory.createFromTemplate(cmd.type(), promoterId, partyA, referenceNumber);

        if (cmd.linkedEventId() != null) {
            shows.findByEvent(cmd.linkedEventId(), promoterId.value())
                    .ifPresentOrElse(s -> contract.linkToShow(s.id(), cmd.linkedEventId()),
                                     () -> contract.withLinkedEventId(cmd.linkedEventId()));
        }
        if (cmd.linkedArtistId() != null) contract.withLinkedArtistId(cmd.linkedArtistId());

        return contractRepository.save(contract);
    }

    private String generateReferenceNumber(PromoterId promoterId) {
        int year  = Year.now().getValue();
        int count = contractRepository.countByPromoterIdForYear(promoterId, year);
        return "GRK-" + year + "-" + String.format("%03d", count + 1);
    }
}
