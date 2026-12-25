package com.gresk.modules.rider.infrastructure.web;

import com.gresk.modules.rider.application.port.in.GetPendingRidersUseCase;
import com.gresk.modules.rider.application.port.in.GetRiderAlertsUseCase;
import com.gresk.modules.rider.application.port.in.MarkRiderAlertReadUseCase;
import com.gresk.modules.rider.infrastructure.web.dto.PendingRiderResponse;
import com.gresk.modules.rider.infrastructure.web.dto.RiderAlertResponse;
import com.gresk.modules.rider.infrastructure.web.mapper.ChecklistWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.web.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/promoter")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Checklist del rider")
@RequiredArgsConstructor
public class RiderAlertController {

    private final GetRiderAlertsUseCase getAlerts;
    private final MarkRiderAlertReadUseCase markRead;
    private final GetPendingRidersUseCase getPending;
    private final ChecklistWebMapper mapper;
    private final SecurityContextService security;

    @GetMapping("/rider-alerts")
    @Operation(summary = "Mis avisos sin leer", description = "De los conciertos a menos de 72 horas con cosas sin confirmar, el último primero.")
    @ApiResponse(responseCode = "200", description = "Una página de avisos")
    @ApiResponse(responseCode = "400", description = "Página no válida")
    public PageResponse<RiderAlertResponse> alerts(
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Hasta 100") @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(getAlerts.execute(security.currentUserId(), PageQuery.of(page, size)).map(mapper::toResponse));
    }

    @PatchMapping("/rider-alerts/{alertId}/read")
    @Operation(summary = "Marcar un aviso como leído")
    @ApiResponse(responseCode = "200", description = "El aviso, leído")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public RiderAlertResponse read(@PathVariable UUID alertId) {
        return mapper.toResponse(markRead.execute(alertId, security.currentUserId()));
    }

    @GetMapping("/pending-riders")
    @Operation(summary = "Conciertos con cosas del rider sin confirmar", description = "Los de los próximos 30 días, el más próximo primero. Sin páginas: son pocos.")
    @ApiResponse(responseCode = "200", description = "Los conciertos, vacío si está todo confirmado")
    public List<PendingRiderResponse> pending() {
        return getPending.execute(security.currentUserId()).stream().map(mapper::toResponse).toList();
    }
}
