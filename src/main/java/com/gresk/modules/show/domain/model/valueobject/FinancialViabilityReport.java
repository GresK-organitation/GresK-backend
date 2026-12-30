package com.gresk.modules.show.domain.model.valueobject;

import java.math.BigDecimal;

/**
 * Resultado de una {@link FinancialSimulation}.
 *
 * @param breakEvenAttendees         entradas que cubren los costes; {@code null} si cada entrada da pérdidas
 * @param breakEvenPercentOfCapacity {@code null} si no hay {@code breakEvenAttendees}
 * @param marginOfSafetyPercent      cuánto puede fallar la previsión sin perder dinero; {@code null} si no se puede calcular
 * @param viable                     si {@code breakEvenAttendees} cabe en el aforo
 */
public record FinancialViabilityReport(BigDecimal totalFixedCosts, BigDecimal variableCostPerAttendee,
                                       BigDecimal contributionMarginPerTicket, Integer breakEvenAttendees,
                                       BigDecimal breakEvenPercentOfCapacity, int projectedAttendance, BigDecimal projectedRevenue,
                                       BigDecimal projectedProfit, BigDecimal marginOfSafetyPercent, boolean viable) {}
