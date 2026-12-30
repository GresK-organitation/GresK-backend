package com.gresk.modules.finance.application.command;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/** @param currency {@code null} para la del contrato; ninguna otra vale */
public record ScheduleDepositCommand(UUID promoterId, UUID contractId, BigDecimal amount, String currency, LocalDate dueDate, String description) {}
