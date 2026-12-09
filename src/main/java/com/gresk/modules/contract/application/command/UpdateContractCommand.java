package com.gresk.modules.contract.application.command;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record UpdateContractCommand(
        String             contractId,
        String             promoterId,
        PartyData          partyA,   // null = no tocar
        PartyData          partyB,   // null = no tocar
        // Performance details
        String             perfVenue,
        LocalDate          perfEventDate,
        Integer            perfDurationMinutes,
        String             perfShowTime,
        // Financial
        BigDecimal         feeAmount,
        String             feeCurrency,
        List<PaymentTermData> paymentTerms,
        WithholdingTaxData withholdingTax,
        // Clauses
        List<ClauseData>   clauses,
        // Administrative
        String             jurisdiction,
        String             contractCity,
        LocalDate          contractDate,
        // Links
        UUID               linkedEventId,
        UUID               linkedArtistId,
        UUID               linkedRiderId,
        com.gresk.modules.contract.domain.model.valueobject.ContractLayout layout   // null = no tocar
) {
    public record PartyData(String name, String taxId, String address, String signatoryName,
                            String signatoryRole, String email, String country, Boolean taxResident) {}
    public record PaymentTermData(BigDecimal percentage, String description, String method, boolean paid) {}
    public record ClauseData(int order, String title, String content) {}
    public record WithholdingTaxData(String type, BigDecimal ratePercentage, BigDecimal taxBase,
                                      BigDecimal withheldAmount, String exemptionReason) {}
}
