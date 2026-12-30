package com.gresk.modules.contract.infrastructure.web;

import com.gresk.modules.contract.application.port.in.GetContractAuditTrailUseCase;
import com.gresk.modules.contract.application.port.in.ListContractVersionsUseCase;
import com.gresk.modules.contract.application.port.in.SaveContractVersionUseCase;
import com.gresk.modules.contract.domain.model.ContractVersion;
import com.gresk.modules.contract.infrastructure.web.dto.AuditTrailEntryResponse;
import com.gresk.modules.contract.infrastructure.web.dto.ContractVersionResponse;
import com.gresk.modules.contract.infrastructure.web.dto.SaveContractVersionRequest;
import com.gresk.modules.contract.infrastructure.web.mapper.ContractWebMapper;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/** Las versiones de un contrato y el registro de lo que ha pasado con él. */
@RestController
@RequestMapping("/api/v1/contracts/{contractId}")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Contratos")
@RequiredArgsConstructor
public class ContractHistoryController {

    private final SaveContractVersionUseCase saveVersion;
    private final ListContractVersionsUseCase listVersions;
    private final GetContractAuditTrailUseCase getAuditTrail;
    private final ContractWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping("/versions")
    @Operation(summary = "Guardar una versión", description = "Una copia de cómo está el contrato ahora, que ya no cambia.")
    @ApiResponse(responseCode = "201", description = "La versión guardada")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "El contrato no existe o es de otra promotora")
    public ResponseEntity<ContractVersionResponse> save(@PathVariable UUID contractId,
                                                        @Valid @RequestBody(required = false) SaveContractVersionRequest request) {
        String summary = request == null ? null : request.changeSummary();
        ContractVersion version = saveVersion.execute(contractId, security.currentUserId(), summary);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(version));
    }

    @GetMapping("/versions")
    @Operation(summary = "Versiones guardadas", description = "La última primero.")
    @ApiResponse(responseCode = "200", description = "Una página de versiones, con todo su contenido")
    @ApiResponse(responseCode = "400", description = "Página no válida")
    @ApiResponse(responseCode = "404", description = "El contrato no existe o es de otra promotora")
    public PageResponse<ContractVersionResponse> versions(
            @PathVariable UUID contractId,
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Hasta 100") @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listVersions.execute(contractId, security.currentUserId(), PageQuery.of(page, size)).map(mapper::toResponse));
    }

    @GetMapping("/audit-trail")
    @Operation(summary = "Registro del contrato", description = "Todo lo que ha pasado con él, lo último primero. No se puede cambiar ni borrar.")
    @ApiResponse(responseCode = "200", description = "Una página del registro")
    @ApiResponse(responseCode = "400", description = "Página no válida")
    @ApiResponse(responseCode = "404", description = "El contrato no existe o es de otra promotora")
    public PageResponse<AuditTrailEntryResponse> auditTrail(
            @PathVariable UUID contractId,
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Hasta 100") @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(getAuditTrail.execute(contractId, security.currentUserId(), PageQuery.of(page, size)).map(AuditTrailEntryResponse::of));
    }
}
