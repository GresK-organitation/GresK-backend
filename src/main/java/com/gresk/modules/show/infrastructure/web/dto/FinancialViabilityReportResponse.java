package com.gresk.modules.show.infrastructure.web.dto;

import com.gresk.modules.show.domain.model.valueobject.FinancialViabilityReport;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

public record FinancialViabilityReportResponse(
        BigDecimal totalFixedCosts,
        BigDecimal variableCostPerAttendee,
        BigDecimal contributionMarginPerTicket,
        @Schema(description = "Entradas que cubren los costes; `null` si cada entrada da pérdidas", example = "112") Integer breakEvenAttendees,
        BigDecimal breakEvenPercentOfCapacity,
        int projectedAttendance,
        BigDecimal projectedRevenue,
        BigDecimal projectedProfit,
        @Schema(description = "Cuánto puede fallar la previsión sin perder dinero", example = "72.00") BigDecimal marginOfSafetyPercent,
        @Schema(description = "Si las entradas necesarias caben en el aforo") boolean viable) {

    public static FinancialViabilityReportResponse from(FinancialViabilityReport report) {
        return new FinancialViabilityReportResponse(report.totalFixedCosts(), report.variableCostPerAttendee(),
                report.contributionMarginPerTicket(), report.breakEvenAttendees(), report.breakEvenPercentOfCapacity(),
                report.projectedAttendance(), report.projectedRevenue(), report.projectedProfit(), report.marginOfSafetyPercent(),
                report.viable());
    }
}
