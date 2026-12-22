package com.gresk.modules.contract.infrastructure.web;

import com.gresk.modules.contract.domain.model.valueobject.CompanyBranding;
import com.gresk.modules.contract.domain.model.valueobject.ContractLayout;
import com.gresk.modules.contract.domain.service.ContractTokens;
import com.gresk.modules.contract.domain.model.AuditTrailEntry;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.ContractVersion;
import com.gresk.modules.contract.domain.model.valueobject.ContractParty;
import com.gresk.modules.contract.domain.model.valueobject.FinancialTerms;
import com.gresk.modules.contract.domain.model.valueobject.PerformanceDetails;
import com.gresk.modules.contract.domain.port.out.ContractStats;
import com.gresk.modules.contract.infrastructure.web.dto.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ContractResponseMapper {

    public ContractResponse toResponse(Contract c) {
        return new ContractResponse(
                c.getId().toString(),
                c.getReferenceNumber(),
                c.getType(),
                c.getStatus(),
                toPartyResponse(c.getPartyA()),
                toPartyResponse(c.getPartyB()),
                toPerformanceResponse(c.getPerformanceDetails()),
                c.getFinancialTerms() != null ? c.getFinancialTerms().feeAmount()  : null,
                c.getFinancialTerms() != null ? c.getFinancialTerms().feeCurrency() : "EUR",
                c.getFinancialTerms() != null ? toPaymentTermResponses(c.getFinancialTerms()) : List.of(),
                toWithholdingTaxResponse(c.getFinancialTerms()),
                c.getClauses().stream()
                        .map(cl -> new ContractResponse.ClauseResponse(cl.order(), cl.title(), cl.content()))
                        .toList(),
                c.getJurisdiction(),
                c.getContractCity(),
                c.getContractDate(),
                c.getLinkedEventId(),
                c.getLinkedShowId(),
                c.getLinkStatus().name(),
                c.getLinkedArtistId(),
                c.getLinkedRiderId(),
                c.getSignedPdfAssetId(),
                c.getShareToken(),
                c.getCurrentVersionNumber(),
                c.getCreatedAt(),
                c.getUpdatedAt(),
                c.getLayout()
        );
    }

    /** @param logoDataUrl logo del contrato ya incrustado, o null */
    public PublicContractResponse toPublicResponse(Contract c, String artistName, String logoDataUrl) {
        ContractResponse full = toResponse(c);
        ContractLayout layout = c.getLayout() != null ? c.getLayout() : ContractLayout.branded(CompanyBranding.none());
        var clauses = full.clauses().stream()
                .map(cl -> new ContractResponse.ClauseResponse(cl.order(),
                        ContractTokens.resolve(cl.title(), c, artistName), ContractTokens.resolve(cl.content(), c, artistName)))
                .toList();
        return new PublicContractResponse(
                full.referenceNumber(), full.type(), full.status(),
                withoutEmail(full.partyA()), withoutEmail(full.partyB()),
                full.performanceDetails(), full.feeAmount(), full.feeCurrency(), full.paymentTerms(),
                clauses, full.jurisdiction(), full.contractCity(), full.contractDate(),
                new PublicContractResponse.Look(layout.title(), ContractTokens.resolve(layout.intro(), c, artistName),
                        layout.footer(), logoDataUrl, layout.logoPosition(), layout.logoSize(), layout.accentColor()));
    }

    public ContractSummaryResponse toSummary(Contract c) {
        return new ContractSummaryResponse(
                c.getId().toString(),
                c.getReferenceNumber(),
                c.getType(),
                c.getStatus(),
                c.getPartyB() != null ? c.getPartyB().name() : null,
                c.getFinancialTerms() != null ? c.getFinancialTerms().feeAmount()  : null,
                c.getFinancialTerms() != null ? c.getFinancialTerms().feeCurrency() : "EUR",
                c.getContractDate(),
                c.getUpdatedAt(),
                c.getLinkedShowId(),
                c.getLinkStatus().name(),
                c.getLinkedArtistId(),
                c.getPerformanceDetails() != null ? c.getPerformanceDetails().eventDate() : null
        );
    }

    public ContractStatsResponse toStatsResponse(ContractStats s) {
        return new ContractStatsResponse(
                s.draftCount(), s.sentCount(), s.deliveredCount(), s.signedCount(),
                s.archivedCount(), s.cancelledCount(), s.voidedCount(),
                s.totalSignedFeeValue(), s.countByType()
        );
    }

    public ContractVersionResponse toVersionResponse(ContractVersion v) {
        return new ContractVersionResponse(
                v.getId().toString(), v.getVersionNumber(), v.getStatus(),
                toPartyResponse(v.getPartyA()), toPartyResponse(v.getPartyB()),
                toPerformanceResponse(v.getPerformanceDetails()),
                v.getFinancialTerms() != null ? v.getFinancialTerms().feeAmount() : null,
                v.getClauses().stream()
                        .map(cl -> new ContractResponse.ClauseResponse(cl.order(), cl.title(), cl.content()))
                        .toList(),
                v.getChangeSummary(), v.getCreatedBy(), v.getCreatedAt());
    }

    public AuditTrailEntryResponse toAuditTrailEntryResponse(AuditTrailEntry e) {
        return new AuditTrailEntryResponse(
                e.getId().toString(), e.getAction(), e.getActor(), e.getOccurredAt(),
                e.getIpAddress(), e.getMetadata(), e.getDocumentHash());
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private ContractResponse.PartyResponse toPartyResponse(ContractParty party) {
        if (party == null) return null;
        return new ContractResponse.PartyResponse(
                party.name(), party.taxId(), party.address(),
                party.signatoryName(), party.signatoryRole(), party.email(),
                party.country(), party.taxResident());
    }

    /** El resto de los datos de la parte figuran en el propio contrato; el email solo sirve para avisarla. */
    private static ContractResponse.PartyResponse withoutEmail(ContractResponse.PartyResponse p) {
        return p == null ? null : new ContractResponse.PartyResponse(p.name(), p.taxId(), p.address(),
                p.signatoryName(), p.signatoryRole(), null, p.country(), p.taxResident());
    }

    private ContractResponse.WithholdingTaxResponse toWithholdingTaxResponse(FinancialTerms ft) {
        if (ft == null || ft.withholdingTax() == null) return null;
        var wht = ft.withholdingTax();
        return new ContractResponse.WithholdingTaxResponse(
                wht.type().name(), wht.ratePercentage(), wht.taxBase(), wht.withheldAmount(), wht.exemptionReason());
    }

    private ContractResponse.PerformanceResponse toPerformanceResponse(PerformanceDetails pd) {
        if (pd == null) return null;
        return new ContractResponse.PerformanceResponse(
                pd.venue(), pd.eventDate(), pd.durationMinutes(), pd.showTime());
    }

    private List<ContractResponse.PaymentTermResponse> toPaymentTermResponses(FinancialTerms ft) {
        if (ft.paymentTerms() == null) return List.of();
        return ft.paymentTerms().stream()
                .map(pt -> new ContractResponse.PaymentTermResponse(
                        pt.percentage(), pt.description(), pt.method(), pt.paid()))
                .toList();
    }
}
