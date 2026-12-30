package com.gresk.modules.contract.infrastructure.web.dto;

import com.gresk.modules.contract.application.command.UpdateContractCommand;
import com.gresk.modules.contract.domain.model.valueobject.FinancialTerms;
import com.gresk.modules.contract.domain.model.valueobject.PaymentTerm;
import com.gresk.modules.contract.domain.model.valueobject.PerformanceDetails;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** El contenido de un borrador, que se guarda mientras se escribe: por eso puede estar a medias. */
public record UpdateContractRequest(
        @Schema(description = "Si no se envía, se conserva") @Valid PartyRequest partyA,
        @Schema(description = "Si no se envía, se conserva") @Valid PartyRequest partyB,
        @Size(max = 255) String perfVenue,
        LocalDate perfEventDate,
        @PositiveOrZero Integer perfDurationMinutes,
        @Schema(example = "22:00") @Size(max = 20) String perfShowTime,
        @Schema(example = "1500.00") @DecimalMin("0") @DecimalMax("9999999999.99") BigDecimal feeAmount,
        @Schema(description = "ISO 4217. EUR si no se envía", example = "EUR") String feeCurrency,
        @Size(max = 100) List<@NotNull @Valid PaymentTermDto> paymentTerms,
        @Valid WithholdingTaxDto withholdingTax,
        @Schema(description = "Si no se envían, se conservan") @Size(max = 200) List<@NotNull @Valid ClauseDto> clauses,
        @Size(max = 255) String jurisdiction,
        @Size(max = 100) String contractCity,
        LocalDate contractDate,
        @Schema(description = "Si no se envía, se conserva") UUID linkedEventId,
        UUID linkedArtistId,
        UUID linkedRiderId,
        @Schema(description = "Si no se envía, se conserva") @Valid LayoutDto layout) {

    public UpdateContractCommand toCommand(UUID contractId, UUID promoterId) {
        List<PaymentTerm> payments = paymentTerms == null ? List.of() : paymentTerms.stream().map(PaymentTermDto::toPaymentTerm).toList();
        return new UpdateContractCommand(contractId, promoterId,
                partyA == null ? null : partyA.toParty(),
                partyB == null ? null : partyB.toParty(),
                new PerformanceDetails(perfVenue, perfEventDate, perfDurationMinutes, perfShowTime),
                new FinancialTerms(feeAmount, feeCurrency, payments, withholdingTax == null ? null : withholdingTax.toWithholdingTax()),
                clauses == null ? null : clauses.stream().map(ClauseDto::toClause).toList(),
                jurisdiction, contractCity, contractDate, linkedEventId, linkedArtistId, linkedRiderId,
                layout == null ? null : layout.toLayout());
    }
}
