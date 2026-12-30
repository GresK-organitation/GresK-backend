package com.gresk.modules.finance.application.command;

import com.gresk.modules.finance.domain.model.valueobject.InvoiceParty;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * @param amount   sin IVA
 * @param currency {@code null} para la del concierto; ninguna otra vale
 * @param confirmDuplicate si ya sabe que hay otra factura con ese número del mismo proveedor
 */
public record RegisterSupplierInvoiceCommand(UUID promoterId, UUID eventId, UUID costLineId, InvoiceParty supplier, String supplierInvoiceNumber,
                                             BigDecimal amount, BigDecimal taxAmount, String currency, LocalDate issueDate, LocalDate dueDate,
                                             boolean confirmDuplicate) {}
