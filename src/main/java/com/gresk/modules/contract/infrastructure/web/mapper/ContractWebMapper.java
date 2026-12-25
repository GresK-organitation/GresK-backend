package com.gresk.modules.contract.infrastructure.web.mapper;

import com.gresk.modules.contract.application.dto.ContractWithLook;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.ContractVersion;
import com.gresk.modules.contract.domain.model.valueobject.CompanyBranding;
import com.gresk.modules.contract.domain.model.valueobject.ContractLayout;
import com.gresk.modules.contract.domain.model.valueobject.ContractLinks;
import com.gresk.modules.contract.domain.model.valueobject.ContractTerms;
import com.gresk.modules.contract.domain.model.valueobject.FinancialTerms;
import com.gresk.modules.contract.domain.service.ContractTokens;
import com.gresk.modules.contract.infrastructure.web.dto.ClauseDto;
import com.gresk.modules.contract.infrastructure.web.dto.ContractResponse;
import com.gresk.modules.contract.infrastructure.web.dto.ContractSummaryResponse;
import com.gresk.modules.contract.infrastructure.web.dto.ContractVersionResponse;
import com.gresk.modules.contract.infrastructure.web.dto.LayoutDto;
import com.gresk.modules.contract.infrastructure.web.dto.LogoResponse;
import com.gresk.modules.contract.infrastructure.web.dto.PartyResponse;
import com.gresk.modules.contract.infrastructure.web.dto.PaymentTermDto;
import com.gresk.modules.contract.infrastructure.web.dto.PerformanceResponse;
import com.gresk.modules.contract.infrastructure.web.dto.PublicContractResponse;
import com.gresk.modules.contract.infrastructure.web.dto.WithholdingTaxDto;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.UnaryOperator;

@Component
public class ContractWebMapper {

    public ContractResponse toResponse(Contract contract) {
        ContractTerms terms = contract.getTerms();
        ContractLinks links = contract.getLinks();
        return new ContractResponse(contract.getId().value(), contract.getReferenceNumber(), contract.getType(), contract.getStatus(),
                PartyResponse.of(terms.partyA()), PartyResponse.of(terms.partyB()), PerformanceResponse.of(terms.performance()),
                terms.feeAmount(), currency(terms), payments(terms), withholding(terms), clauses(terms, UnaryOperator.identity()),
                terms.jurisdiction(), terms.city(), terms.date(), links.eventId(), links.showId(), links.status(), links.artistId(),
                links.riderId(), contract.hasSignedPdf(), contract.getShareToken(), contract.getVersionNumber(), contract.getCreatedAt(),
                contract.getUpdatedAt(), LayoutDto.of(contract.getLayout()));
    }

    public ContractSummaryResponse toSummary(Contract contract) {
        ContractTerms terms = contract.getTerms();
        ContractLinks links = contract.getLinks();
        return new ContractSummaryResponse(contract.getId().value(), contract.getReferenceNumber(), contract.getType(), contract.getStatus(),
                terms.counterpartyName(), terms.feeAmount(), currency(terms), terms.date(), contract.getUpdatedAt(), links.showId(),
                links.status(), links.artistId(), terms.performance() == null ? null : terms.performance().eventDate());
    }

    public ContractVersionResponse toResponse(ContractVersion version) {
        ContractTerms terms = version.getTerms();
        return new ContractVersionResponse(version.getId().value(), version.getVersionNumber(), version.getStatus(),
                PartyResponse.of(terms.partyA()), PartyResponse.of(terms.partyB()), PerformanceResponse.of(terms.performance()),
                terms.feeAmount(), currency(terms), payments(terms), withholding(terms), clauses(terms, UnaryOperator.identity()),
                terms.jurisdiction(), terms.city(), terms.date(), version.getChangeSummary(), version.getCreatedBy(), version.getCreatedAt());
    }

    /** Con los datos entre corchetes ya sustituidos. */
    public PublicContractResponse toPublicResponse(ContractWithLook found) {
        Contract contract = found.contract();
        ContractTerms terms = contract.getTerms();
        ContractLayout layout = contract.getLayout() != null ? contract.getLayout() : ContractLayout.branded(CompanyBranding.none());
        UnaryOperator<String> resolve = text -> ContractTokens.resolve(text, contract, found.artistName());
        var look = new PublicContractResponse.Look(layout.title(), resolve.apply(layout.intro()), layout.footer(),
                found.logo() == null ? null : LogoResponse.of(found.logo()).dataUrl(), layout.logoPosition(), layout.logoSize(), layout.accentColor());
        return new PublicContractResponse(contract.getReferenceNumber(), contract.getType(), contract.getStatus(),
                PartyResponse.withoutEmail(terms.partyA()), PartyResponse.withoutEmail(terms.partyB()), PerformanceResponse.of(terms.performance()),
                terms.feeAmount(), currency(terms), payments(terms), clauses(terms, resolve), terms.jurisdiction(), terms.city(), terms.date(), look);
    }

    private static String currency(ContractTerms terms) {
        return terms.financial() == null ? FinancialTerms.DEFAULT_CURRENCY : terms.financial().feeCurrency();
    }

    private static List<PaymentTermDto> payments(ContractTerms terms) {
        return terms.financial() == null ? List.of() : terms.financial().paymentTerms().stream().map(PaymentTermDto::of).toList();
    }

    private static WithholdingTaxDto withholding(ContractTerms terms) {
        return terms.financial() == null ? null : WithholdingTaxDto.of(terms.financial().withholdingTax());
    }

    private static List<ClauseDto> clauses(ContractTerms terms, UnaryOperator<String> resolve) {
        return terms.clauses().stream()
                .map(clause -> new ClauseDto(clause.order(), resolve.apply(clause.title()), resolve.apply(clause.content()))).toList();
    }
}
