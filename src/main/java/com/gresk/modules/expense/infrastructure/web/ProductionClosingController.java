package com.gresk.modules.expense.infrastructure.web;

import com.gresk.modules.expense.application.port.in.CloseProductionUseCase;
import com.gresk.modules.expense.application.port.in.GetExpenseRegisterUseCase;
import com.gresk.modules.expense.infrastructure.web.dto.CloseProductionRequest;
import com.gresk.modules.expense.infrastructure.web.dto.ExpenseRegisterResponse;
import com.gresk.modules.expense.infrastructure.web.mapper.ExpenseWebMapper;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/shows/{showId}/close")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Gastos")
@RequiredArgsConstructor
public class ProductionClosingController {

    private final CloseProductionUseCase closeProduction;
    private final GetExpenseRegisterUseCase getRegister;
    private final ExpenseWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping
    @Operation(summary = "Cerrar una producción", description = "Los costes salen de sus gastos. Puede quedar algo por pagar.")
    @ApiResponse(responseCode = "200", description = "Los gastos de la producción, ya cerrada")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "Ya está cerrada, no ha terminado o faltan facturas por llegar o revisar")
    public ExpenseRegisterResponse close(@PathVariable UUID showId, @Valid @RequestBody CloseProductionRequest request) {
        closeProduction.execute(showId, security.currentUserId(), request.attendance(), request.revenue());
        return mapper.toResponse(getRegister.execute(showId, security.currentUserId()));
    }
}
