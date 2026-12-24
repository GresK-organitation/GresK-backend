package com.gresk.modules.expense.infrastructure.web;

import com.gresk.modules.expense.application.port.in.AttachExpenseDocumentUseCase;
import com.gresk.modules.expense.application.port.in.GetExpenseDocumentUrlUseCase;
import com.gresk.modules.expense.application.port.in.GetExpenseRegisterUseCase;
import com.gresk.modules.expense.infrastructure.web.dto.ExpenseDocumentResponse;
import com.gresk.modules.expense.infrastructure.web.dto.ExpenseRegisterResponse;
import com.gresk.modules.expense.infrastructure.web.mapper.ExpenseWebMapper;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.web.FileUploads;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/shows/{showId}/expenses/{expenseId}/document")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Gastos")
@RequiredArgsConstructor
public class ExpenseDocumentController {

    private final AttachExpenseDocumentUseCase attachDocument;
    private final GetExpenseDocumentUrlUseCase getDocumentUrl;
    private final GetExpenseRegisterUseCase getRegister;
    private final ExpenseWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping
    @Operation(summary = "Subir la factura de un gasto", description = "Sustituye a la que hubiera.")
    @ApiResponse(responseCode = "200", description = "Los gastos de la producción, ya recalculados")
    @ApiResponse(responseCode = "400", description = "El fichero no se admite")
    @ApiResponse(responseCode = "404", description = "El gasto o la producción no existen o son de otra promotora")
    @ApiResponse(responseCode = "422", description = "Es el caché de un artista: su documento es el contrato")
    public ExpenseRegisterResponse upload(@PathVariable UUID showId, @PathVariable UUID expenseId, @RequestParam("file") MultipartFile file) {
        attachDocument.execute(showId, expenseId, security.currentUserId(), FileUploads.raw(file));
        return mapper.toResponse(getRegister.execute(showId, security.currentUserId()));
    }

    @GetMapping
    @Operation(summary = "Enlace temporal a la factura o al contrato firmado")
    @ApiResponse(responseCode = "200", description = "El enlace")
    @ApiResponse(responseCode = "404", description = "No tiene documento, no existe o es de otra promotora")
    public ExpenseDocumentResponse get(@PathVariable UUID showId, @PathVariable UUID expenseId) {
        return new ExpenseDocumentResponse(getDocumentUrl.execute(showId, expenseId, security.currentUserId()));
    }
}
