package com.gresk.modules.finance.infrastructure.web.dto;

import com.gresk.modules.finance.domain.model.InstallmentPurpose;
import com.gresk.modules.finance.domain.model.InstallmentStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * @param amount             antes de retenciones
 * @param linkedSettlementId {@code null} si no sale de una liquidación
 * @param withholding        {@code null} hasta que se paga
 */
public record PaymentInstallmentResponse(UUID id, InstallmentPurpose purpose, UUID linkedContractId, UUID linkedSettlementId, BigDecimal amount,
                                         String currency, String description, LocalDate dueDate, InstallmentStatus status, LocalDate paidDate,
                                         String paymentMethod, WithholdingResponse withholding) {}
