package com.gresk.modules.finance.infrastructure.web.dto;

import com.gresk.modules.finance.application.command.RegisterSupplierInvoiceCommand;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceParty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record RegisterSupplierInvoiceRequest(
        @NotNull UUID linkedEventId,
        @Schema(description = "El coste del presupuesto con el que se compara") @NotNull UUID linkedCostLineId,
        @Schema(example = "Sonido Centro SL") @NotBlank @Size(max = 255) String supplierName,
        @Schema(example = "B87654321") @Size(max = 50) String supplierTaxId,
        @Size(max = 500) String supplierAddress,
        @Schema(example = "ES") @Pattern(regexp = "[A-Z]{2}", message = "tiene que ser un código de país como ES") String supplierCountry,
        @Email @Size(max = 255) String supplierEmail,
        @Schema(example = "2026/114") @Size(max = 100) String supplierInvoiceNumber,
        @Schema(description = "Sin IVA", example = "800.00") @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal amount,
        @Schema(description = "El IVA", example = "168.00") @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal taxAmount,
        @Schema(description = "Sin indicar, la del concierto. Ninguna otra vale", example = "EUR")
        @Pattern(regexp = "[A-Z]{3}", message = "tiene que ser un código de moneda como EUR") String currency,
        LocalDate issueDate,
        LocalDate dueDate,
        @Schema(description = "Para registrarla aunque ya haya otra con ese número del mismo proveedor") boolean confirmDuplicate) {

    public RegisterSupplierInvoiceCommand toCommand(UUID promoterId) {
        return new RegisterSupplierInvoiceCommand(promoterId, linkedEventId, linkedCostLineId,
                new InvoiceParty(supplierName, supplierTaxId, supplierAddress, supplierCountry, supplierEmail), supplierInvoiceNumber, amount, taxAmount,
                currency, issueDate, dueDate, confirmDuplicate);
    }
}
