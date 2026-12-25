package com.gresk.modules.finance.application.command;

import com.gresk.modules.finance.api.WithholdingKind;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/** @param withholdingRate {@code null} para el tipo por defecto de esa retención */
public record PayInstallmentCommand(UUID installmentId, UUID promoterId, LocalDate paidDate, String paymentMethod, WithholdingKind withholdingKind,
                                    BigDecimal withholdingRate, String exemptionReason) {}
