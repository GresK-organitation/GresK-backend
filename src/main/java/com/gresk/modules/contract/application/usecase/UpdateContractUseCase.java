package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.domain.service.ContractLinkGuard;
import java.util.Objects;
import com.gresk.modules.contract.application.command.UpdateContractCommand;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.ContractId;
import com.gresk.modules.contract.domain.model.valueobject.*;
import com.gresk.modules.contract.domain.exception.ContractEventNotOwnedException;
import com.gresk.modules.contract.domain.exception.ContractNotFoundException;
import com.gresk.modules.contract.domain.exception.ContractNotOwnedException;
import com.gresk.modules.contract.domain.port.out.ContractRepositoryPort;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.shared.domain.port.out.ShowEventLookupPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdateContractUseCase {

    private final ContractRepositoryPort contractRepository;
    private final ShowEventLookupPort lookup;
    private final ContractLinkGuard linkGuard;

    public Contract execute(UpdateContractCommand cmd) {
        Contract contract = contractRepository.findById(ContractId.of(cmd.contractId()))
                .orElseThrow(() -> new ContractNotFoundException(cmd.contractId()));

        if (!contract.getPromoterId().equals(PromoterId.of(cmd.promoterId()))) {
            throw new ContractNotOwnedException();
        }

        if (cmd.partyA() != null) contract.withPartyA(toParty(cmd.partyA()));
        if (cmd.partyB() != null) contract.withPartyB(toParty(cmd.partyB()));

        contract.withPerformanceDetails(toPerformance(cmd));
        contract.withFinancialTerms(toFinancialTerms(cmd));

        if (cmd.clauses() != null) {
            List<ContractClause> clauses = cmd.clauses().stream()
                    .map(c -> new ContractClause(c.order(), c.title(), c.content()))
                    .toList();
            contract.withClauses(clauses);
        }

        contract.withJurisdiction(blankToNull(cmd.jurisdiction()));
        contract.withContractCity(blankToNull(cmd.contractCity()));
        contract.withContractDate(cmd.contractDate());
        if (cmd.linkedEventId() != null) {
            // Un vínculo ya existente (aunque sea antiguo) se respeta; solo se valida el que cambia.
            boolean changed = !cmd.linkedEventId().equals(contract.getLinkedEventId());
            UUID promoterUuid = contract.getPromoterId().value();
            if (changed && !lookup.eventBelongsTo(cmd.linkedEventId(), promoterUuid)) {
                throw new ContractEventNotOwnedException(cmd.linkedEventId());
            }
            lookup.findShowByEvent(cmd.linkedEventId(), promoterUuid)
                    .ifPresentOrElse(s -> contract.linkToShow(s.showId(), cmd.linkedEventId()),
                                     () -> contract.withLinkedEventId(cmd.linkedEventId()));
        }
        // Solo se valida lo que cambia: un vínculo antiguo no impide guardar el resto.
        UUID owner = contract.getPromoterId().value();
        if (!Objects.equals(cmd.linkedArtistId(), contract.getLinkedArtistId())) {
            linkGuard.requireOwnArtist(cmd.linkedArtistId(), owner);
            contract.withLinkedArtistId(cmd.linkedArtistId());
        }
        if (!Objects.equals(cmd.linkedRiderId(), contract.getLinkedRiderId())) {
            linkGuard.requireOwnRider(cmd.linkedRiderId(), owner);
            contract.withLinkedRiderId(cmd.linkedRiderId());
        }

        if (cmd.layout() != null) {
            linkGuard.requireOwnLogo(cmd.layout().logoId(), owner);
            contract.withLayout(cmd.layout());
        }

        return contractRepository.save(contract);
    }

    private static ContractParty toParty(UpdateContractCommand.PartyData p) {
        boolean resident = p.taxResident() == null || p.taxResident();
        ContractParty party = new ContractParty(
                blankToNull(p.name()), blankToNull(p.taxId()), blankToNull(p.address()),
                blankToNull(p.signatoryName()), blankToNull(p.signatoryRole()), blankToNull(p.email()),
                blankToNull(p.country()), resident);
        return party.isEmpty() ? null : party;
    }

    private static PerformanceDetails toPerformance(UpdateContractCommand cmd) {
        String venue = blankToNull(cmd.perfVenue());
        String showTime = blankToNull(cmd.perfShowTime());
        if (venue == null && showTime == null && cmd.perfEventDate() == null && cmd.perfDurationMinutes() == null) {
            return null;
        }
        return new PerformanceDetails(venue, cmd.perfEventDate(), cmd.perfDurationMinutes(), showTime);
    }

    private static FinancialTerms toFinancialTerms(UpdateContractCommand cmd) {
        List<PaymentTerm> terms = cmd.paymentTerms() == null ? List.of() :
                cmd.paymentTerms().stream()
                        .map(p -> new PaymentTerm(p.percentage(), p.description(), p.method(), p.paid()))
                        .toList();
        WithholdingTax wht = cmd.withholdingTax() == null ? null
                : new WithholdingTax(WithholdingTaxType.valueOf(cmd.withholdingTax().type()),
                        cmd.withholdingTax().ratePercentage(), cmd.withholdingTax().taxBase(),
                        cmd.withholdingTax().withheldAmount(), cmd.withholdingTax().exemptionReason());
        if (cmd.feeAmount() == null && terms.isEmpty() && (wht == null || wht.type() == WithholdingTaxType.NONE)) {
            return null;
        }
        String currency = blankToNull(cmd.feeCurrency()) != null ? cmd.feeCurrency() : "EUR";
        return new FinancialTerms(cmd.feeAmount(), currency, terms, wht);
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s;
    }
}
