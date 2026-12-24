package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.application.command.UpdateContractCommand;
import com.gresk.modules.contract.application.port.in.UpdateContractUseCase;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.valueobject.ContractLinks;
import com.gresk.modules.contract.domain.model.valueobject.ContractTerms;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdateContractService implements UpdateContractUseCase {

    private final OwnedContracts ownedContracts;
    private final ContractLinkGuard guard;

    @Override
    public Contract execute(UpdateContractCommand command) {
        return ownedContracts.change(command.contractId(), command.promoterId(), contract -> {
            contract.edit(terms(command, contract.getTerms()));
            contract.link(links(command, contract.getLinks()));
            if (command.layout() != null) {
                guard.requireOwnLogo(command.layout(), command.promoterId());
                contract.design(command.layout());
            }
        });
    }

    private static ContractTerms terms(UpdateContractCommand command, ContractTerms current) {
        return new ContractTerms(
                command.partyA() == null ? current.partyA() : command.partyA(),
                command.partyB() == null ? current.partyB() : command.partyB(),
                command.performance(), command.financial(),
                command.clauses() == null ? current.clauses() : command.clauses(),
                command.jurisdiction(), command.city(), command.date());
    }

    /** Solo se comprueba lo que cambia: un vínculo antiguo que ya no exista no impide guardar el resto. */
    private ContractLinks links(UpdateContractCommand command, ContractLinks current) {
        UUID promoterId = command.promoterId();
        if (!Objects.equals(command.artistId(), current.artistId())) guard.requireOwnArtist(command.artistId(), promoterId);
        if (!Objects.equals(command.riderId(), current.riderId())) guard.requireOwnRider(command.riderId(), promoterId);
        ContractLinks links = current.with(command.artistId(), command.riderId());
        boolean sameEvent = command.eventId() == null || command.eventId().equals(current.eventId());
        return sameEvent ? links : guard.linkToEvent(links, command.eventId(), promoterId);
    }
}
