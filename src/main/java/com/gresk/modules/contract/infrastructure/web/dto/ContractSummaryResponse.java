package com.gresk.modules.contract.infrastructure.web.dto;

import com.gresk.modules.contract.domain.model.ContractStatus;
import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.shared.domain.LinkStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ContractSummaryResponse(
        UUID id,
        @Schema(example = "GRK-2026-001") String referenceNumber,
        ContractType type,
        ContractStatus status,
        String partyBName,
        BigDecimal feeAmount,
        @Schema(description = "ISO 4217", example = "EUR") String feeCurrency,
        LocalDate contractDate,
        Instant updatedAt,
        UUID linkedShowId,
        LinkStatus linkStatus,
        UUID linkedArtistId,
        LocalDate perfEventDate) {}
