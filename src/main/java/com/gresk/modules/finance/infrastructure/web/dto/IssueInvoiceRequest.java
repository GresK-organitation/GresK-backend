package com.gresk.modules.finance.infrastructure.web.dto;

import com.gresk.modules.finance.application.command.IssueInvoiceCommand;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceParty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record IssueInvoiceRequest(
        @NotNull UUID linkedEventId,
        @Schema(example = "Cervezas del Norte SL") @NotBlank @Size(max = 255) String recipientName,
        @Schema(example = "B12345678") @NotBlank @Size(max = 50) String recipientTaxId,
        @Schema(example = "Calle Mayor 1, 28013 Madrid") @NotBlank @Size(max = 500) String recipientAddress,
        @Schema(example = "ES") @Pattern(regexp = "[A-Z]{2}", message = "tiene que ser un código de país como ES") String recipientCountry,
        @Schema(example = "facturas@example.com") @Email @Size(max = 255) String recipientEmail,
        @Schema(description = "Sin indicar, la del concierto", example = "EUR")
        @Pattern(regexp = "[A-Z]{3}", message = "tiene que ser un código de moneda como EUR") String currency,
        @NotEmpty @Size(max = 100) List<@NotNull @Valid Line> lines,
        @Schema(description = "No puede ser futura ni anterior a la última factura emitida ese año") @NotNull LocalDate issueDate,
        @NotNull LocalDate dueDate) {

    @Schema(name = "InvoiceLineRequest")
    public record Line(
            @Schema(example = "Patrocinio del escenario") @NotBlank @Size(max = 500) String description,
            @Schema(example = "1") @Positive int quantity,
            @Schema(description = "Sin IVA", example = "1500.00") @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal unitPriceAmount,
            @Schema(description = "El tipo de IVA", example = "21") @NotNull @DecimalMin("0") @DecimalMax("100") @Digits(integer = 3, fraction = 2)
            BigDecimal taxRatePercentage) {}

    public IssueInvoiceCommand toCommand(UUID promoterId) {
        return new IssueInvoiceCommand(promoterId, linkedEventId,
                new InvoiceParty(recipientName, recipientTaxId, recipientAddress, recipientCountry, recipientEmail), currency,
                lines.stream().map(line -> new IssueInvoiceCommand.Line(line.description(), line.quantity(), line.unitPriceAmount(), line.taxRatePercentage()))
                        .toList(), issueDate, dueDate);
    }
}
