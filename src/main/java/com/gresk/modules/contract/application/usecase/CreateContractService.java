package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.application.command.CreateContractCommand;
import com.gresk.modules.contract.application.port.in.CreateContractUseCase;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.valueobject.AuditAction;
import com.gresk.modules.contract.domain.model.valueobject.ContractClause;
import com.gresk.modules.contract.domain.model.valueobject.ContractLayout;
import com.gresk.modules.contract.domain.model.valueobject.ContractLinks;
import com.gresk.modules.contract.domain.model.valueobject.ContractTerms;
import com.gresk.modules.contract.domain.port.out.CompanyProfileRepository;
import com.gresk.modules.contract.domain.port.out.ContractRepository;
import com.gresk.modules.contract.domain.service.ContractHistory;
import com.gresk.modules.contract.domain.service.ContractTemplateFactory;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CreateContractService implements CreateContractUseCase {

    private final ContractRepository contracts;
    private final CompanyProfileRepository companies;
    private final ContractTemplateFactory templates;
    private final ContractNumbers numbers;
    private final ContractLinkGuard guard;
    private final ContractHistory history;

    @Override
    public Contract execute(CreateContractCommand command) {
        PromoterId promoterId = PromoterId.of(command.promoterId());
        ContractLinks links = links(command);
        List<ContractClause> clauses = command.withSystemClauses() ? templates.clausesFor(command.type()) : List.of();
        ContractLayout layout = ContractLayout.branded(companies.findBranding(promoterId));
        Contract contract = contracts.save(Contract.create(promoterId, command.type(), numbers.next(promoterId),
                ContractTerms.startingWith(command.partyA(), clauses), layout, links));
        history.record(contract, AuditAction.CREATED);
        return contract;
    }

    private ContractLinks links(CreateContractCommand command) {
        guard.requireOwnArtist(command.artistId(), command.promoterId());
        ContractLinks links = ContractLinks.none().with(command.artistId(), null);
        return command.eventId() == null ? links : guard.linkToEvent(links, command.eventId(), command.promoterId());
    }
}
