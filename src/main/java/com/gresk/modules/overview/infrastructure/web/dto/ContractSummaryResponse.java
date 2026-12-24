package com.gresk.modules.overview.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.UUID;

/** @param partyBName la otra parte; {@code null} si no se ha indicado */
@Schema(name = "OverviewContractResponse")
public record ContractSummaryResponse(UUID id, String referenceNumber, String type, String status, String partyBName, BigDecimal feeAmount,
                                      String feeCurrency) {}
