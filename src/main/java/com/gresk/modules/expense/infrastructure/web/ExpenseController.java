package com.gresk.modules.expense.infrastructure.web;

import com.gresk.modules.expense.application.CloseProductionUseCase;
import com.gresk.modules.expense.application.ExpenseQueryService;
import com.gresk.modules.expense.application.ExpenseRegister;
import com.gresk.modules.expense.application.ExpenseService;
import com.gresk.modules.expense.domain.exception.ExpenseNotFoundException;
import com.gresk.modules.expense.domain.exception.ExpenseRuleException;
import com.gresk.modules.expense.domain.model.ExpenseStatus;
import com.gresk.modules.expense.domain.model.ExpenseView;
import com.gresk.modules.expense.domain.port.out.ExpenseRepositoryPort.Production;
import com.gresk.modules.email.domain.exception.ScannerUnavailableException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Cada cambio devuelve el registro completo ya recalculado. */
@Tag(name = "Expenses", description = "Gastos, pagos y cierre de una producción")
@RestController
@RequestMapping("/api/v1")
@PreAuthorize("hasRole('PROMOTER')")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseQueryService    query;
    private final ExpenseService         service;
    private final CloseProductionUseCase closing;

    public record Register(Production production, ExpenseView.Totals totals, List<ExpenseView> expenses,
                           List<CloseProductionUseCase.Blocker> closingBlockers) {
        static Register of(ExpenseRegister r) {
            return new Register(r.production(), r.totals(), r.expenses(), CloseProductionUseCase.blockers(r));
        }
    }

    /** @param open gastos que aún no están pagados del todo. */
    public record Summary(Production production, ExpenseView.Totals totals, List<ExpenseView> open) {}
    public record Created(UUID id, Register register) {}
    public record PayRequest(List<UUID> ids, LocalDate paidDate, String method) {}
    public record CloseRequest(int attendance, BigDecimal revenue) {}

    @Operation(summary = "Totales de gastos de todas las producciones")
    @GetMapping("/expenses/summary")
    public List<Summary> summary(@AuthenticationPrincipal String promoterId) {
        return query.all(UUID.fromString(promoterId)).stream().map(r -> new Summary(r.production(), r.totals(),
                r.expenses().stream().filter(e -> e.status() != ExpenseStatus.PAID).toList())).toList();
    }

    @Operation(summary = "Gastos de una producción")
    @GetMapping("/shows/{showId}/expenses")
    public Register register(@PathVariable UUID showId, @AuthenticationPrincipal String promoterId) {
        return Register.of(query.register(showId, UUID.fromString(promoterId)));
    }

    @Operation(summary = "Añadir un gasto")
    @PostMapping("/shows/{showId}/expenses")
    @ResponseStatus(HttpStatus.CREATED)
    public Created create(@PathVariable UUID showId, @RequestBody ExpenseService.Draft draft,
                          @AuthenticationPrincipal String promoterId) {
        UUID id = service.create(showId, UUID.fromString(promoterId), draft);
        return new Created(id, register(showId, promoterId));
    }

    @Operation(summary = "Copiar los costes del simulador como gastos previstos")
    @PostMapping("/shows/{showId}/expenses/import-simulator")
    public Register importSimulator(@PathVariable UUID showId, @AuthenticationPrincipal String promoterId) {
        service.importSimulator(showId, UUID.fromString(promoterId));
        return register(showId, promoterId);
    }

    @Operation(summary = "Anotar gastos como pagados")
    @PostMapping("/shows/{showId}/expenses/pay")
    public Register pay(@PathVariable UUID showId, @RequestBody PayRequest body, @AuthenticationPrincipal String promoterId) {
        service.pay(showId, UUID.fromString(promoterId), body.ids(), body.paidDate(), body.method());
        return register(showId, promoterId);
    }

    @Operation(summary = "Editar un gasto")
    @PutMapping("/shows/{showId}/expenses/{id}")
    public Register update(@PathVariable UUID showId, @PathVariable UUID id, @RequestBody ExpenseService.Draft draft,
                           @AuthenticationPrincipal String promoterId) {
        service.update(showId, id, UUID.fromString(promoterId), draft);
        return register(showId, promoterId);
    }

    @Operation(summary = "Borrar un gasto")
    @DeleteMapping("/shows/{showId}/expenses/{id}")
    public Register delete(@PathVariable UUID showId, @PathVariable UUID id, @AuthenticationPrincipal String promoterId) {
        service.delete(showId, id, UUID.fromString(promoterId));
        return register(showId, promoterId);
    }

    @Operation(summary = "Aprobar un gasto revisado")
    @PostMapping("/shows/{showId}/expenses/{id}/approve")
    public Register approve(@PathVariable UUID showId, @PathVariable UUID id, @AuthenticationPrincipal String promoterId) {
        service.approve(showId, id, UUID.fromString(promoterId));
        return register(showId, promoterId);
    }

    @Operation(summary = "Deshacer el último paso", description = "Pagado → aprobado; aprobado → por revisar.")
    @PostMapping("/shows/{showId}/expenses/{id}/reopen")
    public Register reopen(@PathVariable UUID showId, @PathVariable UUID id, @AuthenticationPrincipal String promoterId) {
        service.reopen(showId, id, UUID.fromString(promoterId));
        return register(showId, promoterId);
    }

    @Operation(summary = "Subir la factura de un gasto")
    @PostMapping("/shows/{showId}/expenses/{id}/document")
    public Register attach(@PathVariable UUID showId, @PathVariable UUID id, @RequestParam("file") MultipartFile file,
                           @AuthenticationPrincipal String promoterId) throws IOException {
        service.attachDocument(showId, id, UUID.fromString(promoterId), file.getOriginalFilename(),
                file.getContentType(), file.getBytes());
        return register(showId, promoterId);
    }

    @Operation(summary = "Enlace temporal a la factura o al contrato firmado")
    @GetMapping("/shows/{showId}/expenses/{id}/document")
    public Map<String, String> document(@PathVariable UUID showId, @PathVariable UUID id,
                                        @AuthenticationPrincipal String promoterId) {
        return Map.of("url", service.documentUrl(showId, id, UUID.fromString(promoterId)));
    }

    @Operation(summary = "Cerrar la producción", description = "Los costes salen del registro de gastos.")
    @PostMapping("/shows/{showId}/close")
    public Register close(@PathVariable UUID showId, @RequestBody CloseRequest body, @AuthenticationPrincipal String promoterId) {
        closing.close(showId, UUID.fromString(promoterId), body.attendance(), body.revenue());
        return register(showId, promoterId);
    }

    @ExceptionHandler(ExpenseNotFoundException.class)
    ResponseEntity<Map<String, String>> notFound(ExpenseNotFoundException ex) {
        return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(ExpenseRuleException.class)
    ResponseEntity<Map<String, String>> rule(ExpenseRuleException ex) {
        return ResponseEntity.status(422).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<Map<String, String>> badRequest(IllegalArgumentException ex) {
        return ResponseEntity.status(400).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(ScannerUnavailableException.class)
    ResponseEntity<Map<String, String>> scannerDown(ScannerUnavailableException ex) {
        return ResponseEntity.status(503).body(Map.of("error",
                "No se pudo revisar el archivo con el antivirus. Inténtalo de nuevo en unos minutos."));
    }
}
