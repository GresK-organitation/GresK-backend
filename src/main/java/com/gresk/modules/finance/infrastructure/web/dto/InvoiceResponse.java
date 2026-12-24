package com.gresk.modules.finance.infrastructure.web.dto;

import com.gresk.modules.finance.domain.model.InvoiceStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Una factura emitida. En las rectificativas los importes son negativos.
 *
 * @param issuer        como era la promotora al emitirla; sin datos en las facturas antiguas
 * @param taxes         el IVA, por tipos
 * @param rectification qué factura corrige; {@code null} si no es una rectificativa
 */
public record InvoiceResponse(UUID id, UUID linkedEventId, String invoiceNumber, PartyResponse issuer, PartyResponse recipient, List<Line> lines,
                              List<Tax> taxes, BigDecimal subtotal, BigDecimal taxAmount, BigDecimal total, String currency, InvoiceStatus status,
                              LocalDate issueDate, LocalDate dueDate, RectificationResponse rectification) {

    /** @param lineTotal con IVA */
    @Schema(name = "InvoiceLineResponse")
    public record Line(String description, int quantity, BigDecimal unitPriceAmount, BigDecimal taxRatePercentage, BigDecimal lineTotal) {}

    public record Tax(BigDecimal ratePercentage, BigDecimal base, BigDecimal amount) {}

    public record RectificationResponse(UUID invoiceId, String invoiceNumber, String reason) {}
}
