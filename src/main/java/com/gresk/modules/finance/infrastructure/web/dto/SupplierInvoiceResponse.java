package com.gresk.modules.finance.infrastructure.web.dto;

import com.gresk.modules.finance.domain.model.SupplierInvoiceStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * @param amount                 sin IVA
 * @param budgetedAmountSnapshot sin IVA, como estaba al registrarla; {@code null} si era un porcentaje de la taquilla
 * @param deviationPercentage    positivo si cuesta más de lo presupuestado; {@code null} si no hay con qué comparar
 */
public record SupplierInvoiceResponse(UUID id, UUID linkedEventId, UUID linkedCostLineId, String supplierName, String supplierTaxId, String supplierAddress,
                                      String supplierCountry, String supplierEmail, String supplierInvoiceNumber, BigDecimal amount, BigDecimal taxAmount,
                                      BigDecimal total, String currency, LocalDate issueDate, LocalDate dueDate, BigDecimal budgetedAmountSnapshot,
                                      BigDecimal deviationPercentage, boolean deviationExceedsThreshold, SupplierInvoiceStatus status, String disputeReason) {}
