package com.gresk.modules.contract.infrastructure.web.dto;

import com.gresk.modules.contract.domain.model.valueobject.PaymentTerm;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Uno de los pagos en que se divide el caché. En un borrador puede estar a medias. */
public record PaymentTermDto(
        @Schema(description = "Parte del caché", example = "50") @DecimalMin("0") @DecimalMax("100") BigDecimal percentage,
        @Schema(example = "A la firma") @Size(max = 500) String description,
        @Schema(example = "Transferencia") @Size(max = 255) String method,
        boolean paid) {

    public static PaymentTermDto of(PaymentTerm term) {
        return new PaymentTermDto(term.percentage(), term.description(), term.method(), term.paid());
    }

    public PaymentTerm toPaymentTerm() {
        return new PaymentTerm(percentage, description, method, paid);
    }
}
