package com.gresk.modules.contract.infrastructure.web.dto;

import com.gresk.modules.contract.domain.model.ContractStatus;
import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.shared.domain.LinkStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record ContractResponse(
        UUID id,
        @Schema(example = "GRK-2026-001") String referenceNumber,
        ContractType type,
        ContractStatus status,
        PartyResponse partyA,
        PartyResponse partyB,
        PerformanceResponse performanceDetails,
        BigDecimal feeAmount,
        @Schema(description = "ISO 4217", example = "EUR") String feeCurrency,
        List<PaymentTermDto> paymentTerms,
        WithholdingTaxDto withholdingTax,
        List<ClauseDto> clauses,
        String jurisdiction,
        String contractCity,
        LocalDate contractDate,
        UUID linkedEventId,
        UUID linkedShowId,
        LinkStatus linkStatus,
        UUID linkedArtistId,
        UUID linkedRiderId,
        boolean hasSignedPdf,
        @Schema(description = "`null` si no se ha compartido") String shareToken,
        int currentVersionNumber,
        Instant createdAt,
        Instant updatedAt,
        LayoutDto layout) {}
