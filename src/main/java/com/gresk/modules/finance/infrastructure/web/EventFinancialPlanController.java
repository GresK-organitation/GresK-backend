package com.gresk.modules.finance.infrastructure.web;

import com.gresk.modules.finance.application.port.in.AddCostLineUseCase;
import com.gresk.modules.finance.application.port.in.CreateEventFinancialPlanUseCase;
import com.gresk.modules.finance.application.port.in.GetEventFinancialPlanUseCase;
import com.gresk.modules.finance.application.port.in.GetProfitAndLossUseCase;
import com.gresk.modules.finance.application.port.in.RemoveCostLineUseCase;
import com.gresk.modules.finance.application.port.in.UpdateCostLineUseCase;
import com.gresk.modules.finance.domain.model.EventFinancialPlan;
import com.gresk.modules.finance.infrastructure.web.dto.CostLineRequest;
import com.gresk.modules.finance.infrastructure.web.dto.CostLineResponse;
import com.gresk.modules.finance.infrastructure.web.dto.CreateEventFinancialPlanRequest;
import com.gresk.modules.finance.infrastructure.web.dto.EventFinancialPlanResponse;
import com.gresk.modules.finance.infrastructure.web.dto.ProfitAndLossResponse;
import com.gresk.modules.finance.infrastructure.web.mapper.BudgetWebMapper;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import io.swagger.v3.oas.annotations.Operation;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/finance")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Presupuesto", description = "Lo que se espera gastar en un concierto y cómo va su dinero")
@RequiredArgsConstructor
public class EventFinancialPlanController {

    private final CreateEventFinancialPlanUseCase createPlan;
    private final GetEventFinancialPlanUseCase getPlan;
    private final AddCostLineUseCase addCostLine;
    private final UpdateCostLineUseCase updateCostLine;
    private final RemoveCostLineUseCase removeCostLine;
    private final GetProfitAndLossUseCase getProfitAndLoss;
    private final BudgetWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping("/events/{eventId}/plan")
    @Operation(summary = "Abrir el presupuesto de un concierto")
    @ApiResponse(responseCode = "201", description = "El presupuesto, con su dirección en `Location`")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "El concierto no existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "Ese concierto ya tiene presupuesto")
    public ResponseEntity<EventFinancialPlanResponse> create(@PathVariable UUID eventId, @Valid @RequestBody CreateEventFinancialPlanRequest request) {
        EventFinancialPlan plan = createPlan.execute(eventId, security.currentUserId(), request.deviationThresholdPercentage());
        return ResponseEntity.created(location(eventId)).body(mapper.toResponse(plan));
    }

    @GetMapping("/events/{eventId}/plan")
    @Operation(summary = "El presupuesto de un concierto")
    @ApiResponse(responseCode = "200", description = "El presupuesto, con sus costes")
    @ApiResponse(responseCode = "404", description = "No tiene presupuesto o es de otra promotora")
    public EventFinancialPlanResponse get(@PathVariable UUID eventId) {
        return mapper.toResponse(getPlan.execute(eventId, security.currentUserId()));
    }

    @PostMapping("/plans/{planId}/cost-lines")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Añadir un coste", description = "Los fijos llevan importe; los variables, importe o porcentaje de la taquilla sin IVA (la comisión de venta, con IVA).")
    @ApiResponse(responseCode = "201", description = "El coste añadido")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "El presupuesto no existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "Moneda distinta de la del concierto")
    public CostLineResponse addCostLine(@PathVariable UUID planId, @Valid @RequestBody CostLineRequest request) {
        return mapper.toResponse(addCostLine.execute(planId, security.currentUserId(), request.toCommand()));
    }

    @PutMapping("/plans/{planId}/cost-lines/{costLineId}")
    @Operation(summary = "Cambiar un coste")
    @ApiResponse(responseCode = "200", description = "El coste cambiado")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "El presupuesto o el coste no existen, o son de otra promotora")
    @ApiResponse(responseCode = "422", description = "Moneda distinta de la del concierto")
    public CostLineResponse updateCostLine(@PathVariable UUID planId, @PathVariable UUID costLineId, @Valid @RequestBody CostLineRequest request) {
        return mapper.toResponse(updateCostLine.execute(planId, costLineId, security.currentUserId(), request.toCommand()));
    }

    @DeleteMapping("/plans/{planId}/cost-lines/{costLineId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Quitar un coste")
    @ApiResponse(responseCode = "204", description = "Quitado")
    @ApiResponse(responseCode = "404", description = "El presupuesto o el coste no existen, o son de otra promotora")
    @ApiResponse(responseCode = "409", description = "Tiene facturas de proveedor")
    public void removeCostLine(@PathVariable UUID planId, @PathVariable UUID costLineId) {
        removeCostLine.execute(planId, costLineId, security.currentUserId());
    }

    @GetMapping("/events/{eventId}/pnl")
    @Operation(summary = "Cómo va el dinero de un concierto",
            description = "Con los gastos de su producción o, si no tiene ninguno apuntado, con los de su presupuesto.")
    @ApiResponse(responseCode = "200", description = "Lo que entra, lo que cuesta y lo que queda")
    @ApiResponse(responseCode = "404", description = "El concierto no existe, es de otra promotora o no tiene ni gastos ni presupuesto")
    public ProfitAndLossResponse profitAndLoss(@PathVariable UUID eventId) {
        return mapper.toResponse(getProfitAndLoss.execute(eventId, security.currentUserId()));
    }

    private static URI location(UUID eventId) {
        return URI.create("/api/v1/finance/events/" + eventId + "/plan");
    }
}
