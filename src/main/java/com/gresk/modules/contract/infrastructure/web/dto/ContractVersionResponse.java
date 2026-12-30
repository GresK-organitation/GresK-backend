package com.gresk.modules.contract.infrastructure.web.dto;

import com.gresk.modules.contract.domain.model.ContractVersionStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record ContractVersionResponse(
        UUID id,
        int versionNumber,
        ContractVersionStatus status,
        PartyResponse partyA,
        PartyResponse partyB,
        PerformanceResponse performanceDetails,
        BigDecimal feeAmount,
        @Schema(description = "ISO 4217", example = "EUR") String feeCurrency,
        List<PaymentTermDto> paymentTerms,
        WithholdingTaxDto withholdingTax,
        List<ClauseDto> clauses,
        @Schema(description = "`null` en las versiones guardadas antes de que se incluyera") String jurisdiction,
        @Schema(description = "`null` en las versiones guardadas antes de que se incluyera") String contractCity,
        @Schema(description = "`null` en las versiones guardadas antes de que se incluyera") LocalDate contractDate,
        String changeSummary,
        @Schema(description = "El id de la promotora que la guardó") String createdBy,
        Instant createdAt) {}
