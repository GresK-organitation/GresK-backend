package com.gresk.modules.finance.infrastructure.web;

import com.gresk.modules.finance.application.port.in.ApproveSettlementUseCase;
import com.gresk.modules.finance.application.port.in.CalculateSettlementUseCase;
import com.gresk.modules.finance.application.port.in.CorrectSettlementUseCase;
import com.gresk.modules.finance.application.port.in.CreateSettlementAgreementUseCase;
import com.gresk.modules.finance.application.port.in.GetSettlementUseCase;
import com.gresk.modules.finance.application.port.in.ListSettlementsUseCase;
import com.gresk.modules.finance.application.port.in.VoidSettlementAgreementUseCase;
import com.gresk.modules.finance.application.port.in.VoidSettlementUseCase;
import com.gresk.modules.finance.infrastructure.web.dto.CalculateSettlementRequest;
import com.gresk.modules.finance.infrastructure.web.dto.CorrectSettlementRequest;
import com.gresk.modules.finance.infrastructure.web.dto.CreateSettlementAgreementRequest;
import com.gresk.modules.finance.infrastructure.web.dto.SettlementAgreementResponse;
import com.gresk.modules.finance.infrastructure.web.dto.SettlementResponse;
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
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/api/v1/finance/settlements")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Liquidaciones", description = "Cuánto cobra cada artista según lo pactado y la taquilla")
@RequiredArgsConstructor
public class SettlementController {

    private final CreateSettlementAgreementUseCase createAgreement;
    private final VoidSettlementAgreementUseCase voidAgreement;
    private final CalculateSettlementUseCase calculateSettlement;
    private final ApproveSettlementUseCase approveSettlement;
    private final VoidSettlementUseCase voidSettlement;
    private final CorrectSettlementUseCase correctSettlement;
    private final GetSettlementUseCase getSettlement;
    private final ListSettlementsUseCase listSettlements;
    private final ArtistPaymentWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping("/agreements")
    @Operation(summary = "Pactar cómo se reparte la taquilla", description = "De un contrato firmado y vinculado a un concierto. Copia sus datos de ese día.")
    @ApiResponse(responseCode = "201", description = "El acuerdo, con la dirección de las liquidaciones en `Location`")
    @ApiResponse(responseCode = "400", description = "Datos no válidos, o que no son los de ese tipo de acuerdo")
    @ApiResponse(responseCode = "404", description = "El contrato no existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "El contrato ya tiene un acuerdo activo")
    @ApiResponse(responseCode = "422", description = "El contrato no está firmado, no tiene concierto o está en otra moneda")
    public ResponseEntity<SettlementAgreementResponse> createAgreement(@Valid @RequestBody CreateSettlementAgreementRequest request) {
        SettlementAgreementResponse agreement = mapper.toResponse(createAgreement.execute(request.toCommand(security.currentUserId())));
        return ResponseEntity.created(URI.create("/api/v1/finance/settlements")).body(agreement);
    }

    @DeleteMapping("/agreements/{agreementId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Anular un acuerdo", description = "También su borrador de liquidación, si lo tiene.")
    @ApiResponse(responseCode = "204", description = "Anulado")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "Ya está anulado, o tiene una liquidación aprobada o pagada")
    public void voidAgreement(@PathVariable UUID agreementId) {
        voidAgreement.execute(agreementId, security.currentUserId());
    }

    @PostMapping("/agreements/{agreementId}/calculate")
    @Operation(summary = "Calcular la liquidación", description = "Con la taquilla de ahora mismo. Si ya había un borrador, lo recalcula. "
            + "La comisión de venta sale de los gastos; si no está apuntada, hay que indicarla.")
    @ApiResponse(responseCode = "200", description = "La liquidación, en borrador")
    @ApiResponse(responseCode = "404", description = "El acuerdo no existe o es de otra promotora")
    @ApiResponse(responseCode = "400", description = "Comisión no válida")
    @ApiResponse(responseCode = "422", description = "El acuerdo está anulado, la liquidación ya está aprobada o pagada, o falta la comisión de venta")
    public SettlementResponse calculate(@PathVariable UUID agreementId, @Valid @RequestBody(required = false) CalculateSettlementRequest request) {
        return mapper.toResponse(calculateSettlement.execute(agreementId, security.currentUserId(), request == null ? null : request.ticketingCommission()));
    }

    @PostMapping("/{settlementId}/approve")
    @Operation(summary = "Aprobar una liquidación",
            description = "Desde que empieza el concierto. Sustituye los plazos pendientes del contrato por uno solo: lo que le toca al artista "
                    + "menos lo ya pagado.")
    @ApiResponse(responseCode = "200", description = "La liquidación aprobada, o ya pagada si los anticipos la cubren")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "La taquilla ha cambiado desde que se calculó")
    @ApiResponse(responseCode = "422", description = "No es un borrador, o todavía se venden entradas")
    public SettlementResponse approve(@PathVariable UUID settlementId) {
        return mapper.toResponse(approveSettlement.execute(settlementId, security.currentUserId()));
    }

    @PostMapping("/{settlementId}/void")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Anular una liquidación", description = "Cancela su saldo y recupera los plazos que había antes de aprobarla. "
            + "Después se puede calcular otra.")
    @ApiResponse(responseCode = "204", description = "Anulada")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "Ya está pagada o anulada")
    public void voidSettlement(@PathVariable UUID settlementId) {
        voidSettlement.execute(settlementId, security.currentUserId());
    }

    @PostMapping("/{settlementId}/correct")
    @Operation(summary = "Corregir una liquidación",
            description = "Anula la que está mal, si no lo estaba ya, y calcula otra con los datos nuevos. Si algo falla, no cambia nada.")
    @ApiResponse(responseCode = "201", description = "La nueva, en borrador; `Location` apunta a ella")
    @ApiResponse(responseCode = "400", description = "Datos no válidos, o que no son los de ese tipo de acuerdo")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "Ya está pagada, ya se corrigió con otra o falta la comisión de venta")
    public ResponseEntity<SettlementResponse> correct(@PathVariable UUID settlementId, @Valid @RequestBody CorrectSettlementRequest request) {
        SettlementResponse corrected = mapper.toResponse(correctSettlement.execute(request.toCommand(settlementId, security.currentUserId())));
        return ResponseEntity.created(URI.create("/api/v1/finance/settlements/" + corrected.id())).body(corrected);
    }

    @GetMapping("/{settlementId}")
    @Operation(summary = "Una liquidación")
    @ApiResponse(responseCode = "200", description = "La liquidación, con lo pactado")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public SettlementResponse get(@PathVariable UUID settlementId) {
        return mapper.toResponse(getSettlement.execute(settlementId, security.currentUserId()));
    }

    @GetMapping
    @Operation(summary = "Mis liquidaciones", description = "La más reciente primero, también las anuladas.")
    @ApiResponse(responseCode = "200", description = "Una página de liquidaciones")
    public PageResponse<SettlementResponse> list(@RequestParam(defaultValue = "0") int page,
                                                 @Parameter(description = "Hasta 100") @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listSettlements.execute(security.currentUserId(), PageQuery.of(page, size)).map(mapper::toResponse));
    }
}
