package com.gresk.modules.contract.infrastructure.persistence.mapper;

import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.valueobject.ContractLinks;
import com.gresk.modules.contract.domain.model.valueobject.ContractParty;
import com.gresk.modules.contract.domain.model.valueobject.ContractTerms;
import com.gresk.modules.contract.domain.model.valueobject.FinancialTerms;
import com.gresk.modules.contract.domain.model.valueobject.PerformanceDetails;
import com.gresk.modules.contract.domain.model.valueobject.WithholdingTax;
import com.gresk.modules.contract.infrastructure.persistence.entity.ContractEntity;
import com.gresk.modules.contract.infrastructure.persistence.entity.FinancialEmbeddable;
import com.gresk.modules.contract.infrastructure.persistence.entity.PartyEmbeddable;
import com.gresk.modules.contract.infrastructure.persistence.entity.PerformanceEmbeddable;
import com.gresk.shared.domain.id.ContractId;
import com.gresk.shared.domain.id.PromoterId;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ContractEntityMapper {

    /** Una parte sin datos: ser residente fiscal es lo que se da por hecho. */
    private static final ContractParty NOBODY = new ContractParty(null, null, null, null, null, null, null, true);

    public Contract toDomain(ContractEntity entity) {
        ContractTerms terms = new ContractTerms(party(entity.getPartyA()), party(entity.getPartyB()), performance(entity.getPerformance()),
                financial(entity.getFinancial()), entity.getClauses(), entity.getJurisdiction(), entity.getContractCity(), entity.getContractDate());
        ContractLinks links = new ContractLinks(entity.getShowId(), entity.getLinkedEventId(), entity.getLinkStatus(),
                entity.getLinkedArtistId(), entity.getLinkedRiderId());
        return Contract.reconstitute(ContractId.of(entity.getId()), PromoterId.of(entity.getPromoterId()), entity.getType(),
                entity.getReferenceNumber(), entity.getStatus(), terms, entity.getLayout(), links, entity.getSignedPdfKey(),
                entity.getShareToken(), entity.getCurrentVersionNumber(), entity.getCreatedAt(), entity.getUpdatedAt());
    }

    public ContractEntity toEntity(Contract contract) {
        ContractTerms terms = contract.getTerms();
        ContractLinks links = contract.getLinks();
        return ContractEntity.builder()
                .id(contract.getId().value())
                .promoterId(contract.getPromoterId().value())
                .type(contract.getType())
                .referenceNumber(contract.getReferenceNumber())
                .status(contract.getStatus())
                .partyA(party(terms.partyA()))
                .partyB(party(terms.partyB()))
                .performance(performance(terms.performance()))
                .financial(financial(terms.financial()))
                .clauses(terms.clauses())
                .jurisdiction(terms.jurisdiction())
                .contractCity(terms.city())
                .contractDate(terms.date())
                .layout(contract.getLayout())
                .showId(links.showId())
                .linkedEventId(links.eventId())
                .linkStatus(links.status())
                .linkedArtistId(links.artistId())
                .linkedRiderId(links.riderId())
                .signedPdfKey(contract.getSignedPdfKey())
                .shareToken(contract.getShareToken())
                .currentVersionNumber(contract.getVersionNumber())
                .createdAt(contract.getCreatedAt())
                .updatedAt(contract.getUpdatedAt())
                .build();
    }

    private static ContractParty party(PartyEmbeddable party) {
        return new ContractParty(party.getName(), party.getTaxId(), party.getAddress(), party.getSignatoryName(), party.getSignatoryRole(),
                party.getEmail(), party.getCountry(), party.isTaxResident());
    }

    private static PartyEmbeddable party(ContractParty party) {
        ContractParty saved = party == null ? NOBODY : party;
        return new PartyEmbeddable(saved.name(), saved.taxId(), saved.address(), saved.signatoryName(), saved.signatoryRole(),
                saved.email(), saved.country(), saved.taxResident());
    }

    private static PerformanceDetails performance(PerformanceEmbeddable performance) {
        return performance == null ? null : new PerformanceDetails(performance.getVenue(), performance.getEventDate(),
                performance.getDurationMinutes(), performance.getShowTime());
    }

    private static PerformanceEmbeddable performance(PerformanceDetails performance) {
        return performance == null ? null : new PerformanceEmbeddable(performance.venue(), performance.eventDate(),
                performance.durationMinutes(), performance.showTime());
    }

    private static FinancialTerms financial(FinancialEmbeddable terms) {
        WithholdingTax tax = new WithholdingTax(terms.getWhtType(), terms.getWhtRatePercentage(), terms.getWhtTaxBase(),
                terms.getWhtWithheldAmount(), terms.getWhtExemptionReason());
        return new FinancialTerms(terms.getFeeAmount(), terms.getFeeCurrency(), terms.getPaymentTerms(), tax);
    }

    private static FinancialEmbeddable financial(FinancialTerms terms) {
        FinancialTerms saved = terms == null ? new FinancialTerms(null, null, List.of(), null) : terms;
        WithholdingTax tax = saved.withholdingTax() == null ? WithholdingTax.none() : saved.withholdingTax();
        return FinancialEmbeddable.builder()
                .feeAmount(saved.feeAmount())
                .feeCurrency(saved.feeCurrency())
                .paymentTerms(saved.paymentTerms())
                .whtType(tax.type())
                .whtRatePercentage(tax.ratePercentage())
                .whtTaxBase(tax.taxBase())
                .whtWithheldAmount(tax.withheldAmount())
                .whtExemptionReason(tax.exemptionReason())
                .build();
    }
}
