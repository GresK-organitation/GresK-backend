package com.gresk.modules.contract.infrastructure.web;

import com.gresk.modules.contract.application.port.in.DeleteContractBlueprintUseCase;
import com.gresk.modules.contract.application.port.in.GetContractBlueprintUseCase;
import com.gresk.modules.contract.application.port.in.ListContractBlueprintsUseCase;
import com.gresk.modules.contract.application.port.in.SaveContractBlueprintUseCase;
import com.gresk.modules.contract.infrastructure.web.dto.BlueprintResponse;
import com.gresk.modules.contract.infrastructure.web.dto.SaveBlueprintRequest;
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
@RequestMapping("/api/v1/contract-blueprints")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Plantillas de contrato", description = "Contratos ya preparados para empezar: los de GresK y los de cada promotora")
@RequiredArgsConstructor
public class ContractBlueprintController {

    private final ListContractBlueprintsUseCase listBlueprints;
    private final GetContractBlueprintUseCase getBlueprint;
    private final SaveContractBlueprintUseCase saveBlueprint;
    private final DeleteContractBlueprintUseCase deleteBlueprint;
    private final SecurityContextService security;

    @GetMapping
    @Operation(summary = "Plantillas que puedo usar", description = "Primero las de GresK y después las propias, por nombre.")
    @ApiResponse(responseCode = "200", description = "Una página de plantillas")
    @ApiResponse(responseCode = "400", description = "Página no válida")
    public PageResponse<BlueprintResponse> list(
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Hasta 100") @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listBlueprints.execute(security.currentUserId(), PageQuery.of(page, size)).map(BlueprintResponse::of));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Una plantilla")
    @ApiResponse(responseCode = "200", description = "La plantilla")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public BlueprintResponse getById(@PathVariable UUID id) {
        return BlueprintResponse.of(getBlueprint.execute(id, security.currentUserId()));
    }

    @PostMapping
    @Operation(summary = "Crear una plantilla propia")
    @ApiResponse(responseCode = "201", description = "La plantilla, con su dirección en `Location`")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "422", description = "El logo no existe o es de otra promotora")
    public ResponseEntity<BlueprintResponse> create(@Valid @RequestBody SaveBlueprintRequest request) {
        BlueprintResponse created = BlueprintResponse.of(saveBlueprint.create(security.currentUserId(), request.toContent()));
        return ResponseEntity.created(URI.create("/api/v1/contract-blueprints/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Cambiar una plantilla propia", description = "Los contratos que ya se han hecho con ella no cambian.")
    @ApiResponse(responseCode = "200", description = "La plantilla guardada")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "403", description = "Es de GresK")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "Otra petición la ha cambiado a la vez")
    @ApiResponse(responseCode = "422", description = "El logo no existe o es de otra promotora")
    public BlueprintResponse update(@PathVariable UUID id, @Valid @RequestBody SaveBlueprintRequest request) {
        return BlueprintResponse.of(saveBlueprint.update(id, security.currentUserId(), request.toContent()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Borrar una plantilla propia", description = "Los contratos que ya se han hecho con ella no cambian.")
    @ApiResponse(responseCode = "204", description = "Borrada")
    @ApiResponse(responseCode = "403", description = "Es de GresK")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        deleteBlueprint.execute(id, security.currentUserId());
        return ResponseEntity.noContent().build();
    }
}
