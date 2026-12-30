package com.gresk.modules.finance.infrastructure.persistence.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

/** Una línea de factura tal como se guarda en {@code invoices.lines}. Los nombres no se pueden cambiar: hay facturas escritas con ellos. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record InvoiceLineJson(String description, int quantity, Price unitPrice, BigDecimal taxRatePercentage) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Price(BigDecimal amount, String currency) {}
}
