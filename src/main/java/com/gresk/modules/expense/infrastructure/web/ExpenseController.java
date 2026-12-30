package com.gresk.modules.expense.infrastructure.web;

import com.gresk.modules.expense.application.port.in.ApproveExpenseUseCase;
import com.gresk.modules.expense.application.port.in.CreateExpenseUseCase;
import com.gresk.modules.expense.application.port.in.DeleteExpenseUseCase;
import com.gresk.modules.expense.application.port.in.GetExpenseRegisterUseCase;
import com.gresk.modules.expense.application.port.in.ImportPlannedCostsUseCase;
import com.gresk.modules.expense.application.port.in.ListExpenseRegistersUseCase;
import com.gresk.modules.expense.application.port.in.PayExpensesUseCase;
import com.gresk.modules.expense.application.port.in.ReopenExpenseUseCase;
import com.gresk.modules.expense.application.port.in.UpdateExpenseUseCase;
import com.gresk.modules.expense.infrastructure.web.dto.CreatedExpenseResponse;
import com.gresk.modules.expense.infrastructure.web.dto.ExpenseRegisterResponse;
import com.gresk.modules.expense.infrastructure.web.dto.ExpenseRequest;
import com.gresk.modules.expense.infrastructure.web.dto.ExpenseSummaryResponse;
import com.gresk.modules.expense.infrastructure.web.dto.PayExpensesRequest;
import com.gresk.modules.expense.infrastructure.web.mapper.ExpenseWebMapper;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

/** Cada cambio devuelve el registro completo, ya recalculado. */
@RestController
@RequestMapping("/api/v1")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Gastos", description = "Los gastos y pagos de una producción")
@RequiredArgsConstructor
public class ExpenseController {

    private final GetExpenseRegisterUseCase getRegister;
    private final ListExpenseRegistersUseCase listRegisters;
    private final CreateExpenseUseCase createExpense;
    private final UpdateExpenseUseCase updateExpense;
    private final DeleteExpenseUseCase deleteExpense;
    private final ApproveExpenseUseCase approveExpense;
    private final ReopenExpenseUseCase reopenExpense;
    private final PayExpensesUseCase payExpenses;
    private final ImportPlannedCostsUseCase importPlannedCosts;
    private final ExpenseWebMapper mapper;
    private final SecurityContextService security;

    @GetMapping("/expenses/summary")
    @Operation(summary = "Los gastos de todas mis producciones", description = "Los totales de cada una y lo que queda por pagar.")
    @ApiResponse(responseCode = "200", description = "Una entrada por producción, la fecha más lejana primero")
    public List<ExpenseSummaryResponse> summary() {
        return listRegisters.execute(security.currentUserId()).stream().map(mapper::toSummary).toList();
    }

    @GetMapping("/shows/{showId}/expenses")
    @Operation(summary = "Los gastos de una producción")
    @ApiResponse(responseCode = "200", description = "Los gastos con sus totales y lo que impide cerrarla")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public ExpenseRegisterResponse get(@PathVariable UUID showId) {
        return mapper.toResponse(getRegister.execute(showId, security.currentUserId()));
    }

    @PostMapping("/shows/{showId}/expenses")
    @Operation(summary = "Añadir un gasto")
    @ApiResponse(responseCode = "201", description = "El gasto, con la dirección del registro en `Location`")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "Ya hay otra factura con ese número del mismo beneficiario")
    @ApiResponse(responseCode = "422", description = "La producción ya está cerrada")
    public ResponseEntity<CreatedExpenseResponse> create(@PathVariable UUID showId, @Valid @RequestBody ExpenseRequest request) {
        UUID id = createExpense.execute(showId, security.currentUserId(), request.toCommand()).value();
        return ResponseEntity.created(URI.create("/api/v1/shows/" + showId + "/expenses")).body(new CreatedExpenseResponse(id, get(showId)));
    }

    @PutMapping("/shows/{showId}/expenses/{expenseId}")
    @Operation(summary = "Cambiar un gasto", description = "Si cambia la factura, hay que volver a aprobarlo. Del caché de un artista solo cambian "
            + "el IVA, la retención, el IBAN y la nota.")
    @ApiResponse(responseCode = "200", description = "Los gastos de la producción, ya recalculados")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "El gasto o la producción no existen o son de otra promotora")
    @ApiResponse(responseCode = "409", description = "Ya hay otra factura con ese número del mismo beneficiario")
    @ApiResponse(responseCode = "422", description = "Ya está pagado o la producción está cerrada")
    public ExpenseRegisterResponse update(@PathVariable UUID showId, @PathVariable UUID expenseId, @Valid @RequestBody ExpenseRequest request) {
        updateExpense.execute(showId, expenseId, security.currentUserId(), request.toCommand());
        return get(showId);
    }

    @DeleteMapping("/shows/{showId}/expenses/{expenseId}")
    @Operation(summary = "Borrar un gasto")
    @ApiResponse(responseCode = "200", description = "Los gastos de la producción, ya recalculados")
    @ApiResponse(responseCode = "404", description = "El gasto o la producción no existen o son de otra promotora")
    @ApiResponse(responseCode = "422", description = "Está pagado, viene de un contrato o la producción está cerrada")
    public ExpenseRegisterResponse delete(@PathVariable UUID showId, @PathVariable UUID expenseId) {
        deleteExpense.execute(showId, expenseId, security.currentUserId());
        return get(showId);
    }

    @PostMapping("/shows/{showId}/expenses/{expenseId}/approve")
    @Operation(summary = "Aprobar un gasto revisado")
    @ApiResponse(responseCode = "200", description = "Los gastos de la producción, ya recalculados")
    @ApiResponse(responseCode = "404", description = "El gasto o la producción no existen o son de otra promotora")
    @ApiResponse(responseCode = "422", description = "No está por revisar o es el caché de un artista")
    public ExpenseRegisterResponse approve(@PathVariable UUID showId, @PathVariable UUID expenseId) {
        approveExpense.execute(showId, expenseId, security.currentUserId());
        return get(showId);
    }

    @PostMapping("/shows/{showId}/expenses/{expenseId}/reopen")
    @Operation(summary = "Deshacer el último paso", description = "De pagado a aprobado, o de aprobado a por revisar.")
    @ApiResponse(responseCode = "200", description = "Los gastos de la producción, ya recalculados")
    @ApiResponse(responseCode = "404", description = "El gasto o la producción no existen o son de otra promotora")
    @ApiResponse(responseCode = "422", description = "No está aprobado, es el caché de un artista o la producción está cerrada")
    public ExpenseRegisterResponse reopen(@PathVariable UUID showId, @PathVariable UUID expenseId) {
        reopenExpense.execute(showId, expenseId, security.currentUserId());
        return get(showId);
    }

    @PostMapping("/shows/{showId}/expenses/pay")
    @Operation(summary = "Anotar gastos como pagados", description = "O se anotan todos o ninguno. De un artista se paga su siguiente plazo.")
    @ApiResponse(responseCode = "200", description = "Los gastos de la producción, ya recalculados")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "El gasto o la producción no existen o son de otra promotora")
    @ApiResponse(responseCode = "422", description = "Alguno no está aprobado, ya está pagado o le falta el IBAN")
    public ExpenseRegisterResponse pay(@PathVariable UUID showId, @Valid @RequestBody PayExpensesRequest request) {
        payExpenses.execute(showId, security.currentUserId(), request.toCommand());
        return get(showId);
    }

    @PostMapping("/shows/{showId}/expenses/import-simulator")
    @Operation(summary = "Copiar los costes del simulador como gastos previstos")
    @ApiResponse(responseCode = "200", description = "Los gastos de la producción, ya recalculados")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "Ya hay gastos apuntados o la producción está cerrada")
    public ExpenseRegisterResponse importSimulator(@PathVariable UUID showId) {
        importPlannedCosts.execute(showId, security.currentUserId());
        return get(showId);
    }
}
