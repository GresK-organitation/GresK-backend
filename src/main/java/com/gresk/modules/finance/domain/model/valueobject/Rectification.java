package com.gresk.modules.finance.domain.model.valueobject;

import com.gresk.modules.finance.domain.model.InvoiceId;

import java.time.LocalDate;

/** Qué factura corrige una rectificativa y por qué. */
public record Rectification(InvoiceId invoiceId, String invoiceNumber, LocalDate issueDate, String reason) {}
