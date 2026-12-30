package com.gresk.modules.finance.domain.model.valueobject;

import java.math.BigDecimal;

/** Lo que suma cada tipo de IVA en una factura. */
public record InvoiceTax(BigDecimal ratePercentage, BigDecimal base, BigDecimal amount) {}
