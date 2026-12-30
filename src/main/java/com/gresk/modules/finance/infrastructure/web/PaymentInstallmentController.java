package com.gresk.modules.finance.infrastructure.web;

import com.gresk.modules.finance.application.port.in.CalculateWithholdingUseCase;
import com.gresk.modules.finance.application.port.in.CancelInstallmentUseCase;
import com.gresk.modules.finance.application.port.in.ListContractInstallmentsUseCase;
import com.gresk.modules.finance.application.port.in.PayInstallmentUseCase;
import com.gresk.modules.finance.application.port.in.ScheduleDepositUseCase;
import com.gresk.modules.finance.infrastructure.web.dto.CalculateWithholdingRequest;
import com.gresk.modules.finance.infrastructure.web.dto.PayInstallmentRequest;
import com.gresk.modules.finance.infrastructure.web.dto.PaymentInstallmentResponse;
import com.gresk.modules.finance.infrastructure.web.dto.ScheduleDepositRequest;
import com.gresk.modules.finance.infrastructure.web.dto.WithholdingResponse;
import com.gresk.modules.finance.infrastructure.web.mapper.ArtistPaymentWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.web.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/finance/installments")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Pagos a artistas", description = "Anticipos y saldos de cada contrato, con sus retenciones")
@RequiredArgsConstructor
public class PaymentInstallmentController {

    private final ScheduleDepositUseCase scheduleDeposit;
    private final PayInstallmentUseCase payInstallment;
    private final CancelInstallmentUseCase cancelInstallment;
    private final ListContractInstallmentsUseCase listInstallments;
    private final CalculateWithholdingUseCase calculateWithholding;
    private final ArtistPaymentWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping("/deposits")
    @Operation(summary = "Apuntar un anticipo")
    @ApiResponse(responseCode = "201", description = "El plazo, con la dirección de los de su contrato en `Location`")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "El contrato no existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "Moneda distinta de la del contrato")
    public ResponseEntity<PaymentInstallmentResponse> scheduleDeposit(@Valid @RequestBody ScheduleDepositRequest request) {
        PaymentInstallmentResponse deposit = mapper.toResponse(scheduleDeposit.execute(request.toCommand(security.currentUserId())));
        return ResponseEntity.created(URI.create("/api/v1/finance/installments/contracts/" + deposit.linkedContractId())).body(deposit);
    }

    @PostMapping("/{installmentId}/pay")
    @Operation(summary = "Anotar el pago de un plazo", description = "Solo deja constancia: no mueve dinero. Con el último pago, la liquidación pasa a pagada.")
    @ApiResponse(responseCode = "200", description = "El plazo, con su retención")
    @ApiResponse(responseCode = "400", description = "Datos no válidos o fecha futura")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "Ya está pagado o cancelado")
    public PaymentInstallmentResponse pay(@PathVariable UUID installmentId, @Valid @RequestBody PayInstallmentRequest request) {
        return mapper.toResponse(payInstallment.execute(request.toCommand(installmentId, security.currentUserId())));
    }

    @PostMapping("/{installmentId}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Cancelar un plazo pendiente")
    @ApiResponse(responseCode = "204", description = "Cancelado")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "Ya está pagado o cancelado")
    public void cancel(@PathVariable UUID installmentId) {
        cancelInstallment.execute(installmentId, security.currentUserId());
    }

    @GetMapping("/contracts/{contractId}")
    @Operation(summary = "El calendario de pagos de un contrato", description = "Por fecha de vencimiento, con los pagados y los cancelados.")
    @ApiResponse(responseCode = "200", description = "Una página de plazos")
    public PageResponse<PaymentInstallmentResponse> list(@PathVariable UUID contractId, @RequestParam(defaultValue = "0") int page,
                                                         @Parameter(description = "Hasta 100") @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listInstallments.execute(contractId, security.currentUserId(), PageQuery.of(page, size)).map(mapper::toResponse));
    }

    @PostMapping("/withholding/calculate")
    @Operation(summary = "Calcular una retención", description = "No guarda nada. Los tipos por defecto son orientativos.")
    @ApiResponse(responseCode = "200", description = "Lo que se retiene y lo que cobra el artista")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    public WithholdingResponse calculateWithholding(@Valid @RequestBody CalculateWithholdingRequest request) {
        return mapper.toResponse(calculateWithholding.execute(request.toQuery()));
    }
}
