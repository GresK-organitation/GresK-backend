package com.gresk.modules.contract.infrastructure.web;

import com.gresk.modules.contract.application.port.in.CreateClauseTemplateUseCase;
import com.gresk.modules.contract.application.port.in.DeactivateClauseTemplateUseCase;
import com.gresk.modules.contract.application.port.in.ListClauseTemplatesUseCase;
import com.gresk.modules.contract.application.port.in.UpdateClauseTemplateUseCase;
import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.modules.contract.infrastructure.web.dto.ClauseTemplateResponse;
import com.gresk.modules.contract.infrastructure.web.dto.SaveClauseTemplateRequest;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.web.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/clause-templates")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Cláusulas", description = "Catálogo de cláusulas para los contratos: las de GresK y las de cada promotora")
@RequiredArgsConstructor
public class ClauseTemplateController {

    private final ListClauseTemplatesUseCase listClauses;
    private final CreateClauseTemplateUseCase createClause;
    private final UpdateClauseTemplateUseCase updateClause;
    private final DeactivateClauseTemplateUseCase deactivateClause;
    private final SecurityContextService security;

    @GetMapping
    @Operation(summary = "Cláusulas que puedo usar",
            description = "Con un tipo de contrato, las que valen para él: primero las de GresK y después las propias. Sin tipo, solo las propias.")
    @ApiResponse(responseCode = "200", description = "Una página de cláusulas")
    @ApiResponse(responseCode = "400", description = "Tipo o página no válidos")
    public PageResponse<ClauseTemplateResponse> list(
            @RequestParam(required = false) ContractType type,
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Hasta 100") @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listClauses.execute(security.currentUserId(), type, PageQuery.of(page, size)).map(ClauseTemplateResponse::of));
    }

    @PostMapping
    @Operation(summary = "Crear una cláusula propia")
    @ApiResponse(responseCode = "201", description = "La cláusula, con su dirección en `Location`")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    public ResponseEntity<ClauseTemplateResponse> create(@Valid @RequestBody SaveClauseTemplateRequest request) {
        ClauseTemplateResponse created = ClauseTemplateResponse.of(createClause.execute(security.currentUserId(), request.toContent()));
        return ResponseEntity.created(URI.create("/api/v1/clause-templates/" + created.id())).body(created);
    }

    @PutMapping("/{templateId}")
    @Operation(summary = "Cambiar una cláusula propia", description = "Los contratos que ya la usan no cambian.")
    @ApiResponse(responseCode = "200", description = "La cláusula, con una versión más")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "403", description = "Es de GresK")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "Otra petición la ha cambiado a la vez")
    public ClauseTemplateResponse update(@PathVariable UUID templateId, @Valid @RequestBody SaveClauseTemplateRequest request) {
        return ClauseTemplateResponse.of(updateClause.execute(templateId, security.currentUserId(), request.toContent()));
    }

    @DeleteMapping("/{templateId}")
    @Operation(summary = "Quitar una cláusula propia", description = "Deja de ofrecerse. Los contratos que ya la usan no cambian.")
    @ApiResponse(responseCode = "204", description = "Quitada")
    @ApiResponse(responseCode = "403", description = "Es de GresK")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public ResponseEntity<Void> deactivate(@PathVariable UUID templateId) {
        deactivateClause.execute(templateId, security.currentUserId());
        return ResponseEntity.noContent().build();
    }
}
