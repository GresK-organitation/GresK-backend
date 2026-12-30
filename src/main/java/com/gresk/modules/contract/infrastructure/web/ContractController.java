package com.gresk.modules.contract.infrastructure.web;

import com.gresk.modules.contract.application.port.in.AssignContractUseCase;
import com.gresk.modules.contract.application.port.in.CloneContractUseCase;
import com.gresk.modules.contract.application.port.in.CreateContractUseCase;
import com.gresk.modules.contract.application.port.in.GetContractUseCase;
import com.gresk.modules.contract.application.port.in.ListContractsUseCase;
import com.gresk.modules.contract.application.port.in.UpdateContractUseCase;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.ContractStatus;
import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.modules.contract.infrastructure.web.dto.ContractResponse;
import com.gresk.modules.contract.infrastructure.web.dto.ContractSummaryResponse;
import com.gresk.modules.contract.infrastructure.web.dto.CreateContractFromTemplateRequest;
import com.gresk.modules.contract.infrastructure.web.dto.CreateContractRequest;
import com.gresk.modules.contract.infrastructure.web.dto.LinkContractRequest;
import com.gresk.modules.contract.infrastructure.web.dto.UpdateContractRequest;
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
@RequestMapping("/api/v1/contracts")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Contratos", description = "Los contratos de una promotora, desde el borrador hasta la firma")
@RequiredArgsConstructor
public class ContractController {

    private final CreateContractUseCase createContract;
    private final GetContractUseCase getContract;
    private final ListContractsUseCase listContracts;
    private final UpdateContractUseCase updateContract;
    private final CloneContractUseCase cloneContract;
    private final AssignContractUseCase assignContract;
    private final ContractWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping
    @Operation(summary = "Crear un contrato en blanco", description = "Queda en borrador, con la marca de la promotora y sin cláusulas.")
    @ApiResponse(responseCode = "201", description = "El contrato, con su dirección en `Location`")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    public ResponseEntity<ContractResponse> create(@Valid @RequestBody CreateContractRequest request) {
        return created(createContract.execute(request.toCommand(security.currentUserId())));
    }

    @PostMapping("/from-template")
    @Operation(summary = "Crear un contrato con las cláusulas de su tipo", description = "Copia las cláusulas de sistema y, si se indica, lo vincula a un evento.")
    @ApiResponse(responseCode = "201", description = "El contrato, con su dirección en `Location`")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "422", description = "El evento o el artista no existen o son de otra promotora")
    public ResponseEntity<ContractResponse> createFromTemplate(@Valid @RequestBody CreateContractFromTemplateRequest request) {
        return created(createContract.execute(request.toCommand(security.currentUserId())));
    }

    @GetMapping
    @Operation(summary = "Mis contratos", description = "El último actualizado primero. Los filtros se pueden combinar.")
    @ApiResponse(responseCode = "200", description = "Una página de contratos, resumidos")
    @ApiResponse(responseCode = "400", description = "Filtro o página no válidos")
    public PageResponse<ContractSummaryResponse> list(
            @RequestParam(required = false) ContractStatus status,
            @RequestParam(required = false) ContractType type,
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Hasta 100") @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listContracts.execute(security.currentUserId(), status, type, PageQuery.of(page, size)).map(mapper::toSummary));
    }

    @GetMapping("/{contractId}")
    @Operation(summary = "Un contrato")
    @ApiResponse(responseCode = "200", description = "El contrato entero")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public ContractResponse getById(@PathVariable UUID contractId) {
        return mapper.toResponse(getContract.execute(contractId, security.currentUserId()));
    }

    @PutMapping("/{contractId}")
    @Operation(summary = "Guardar un borrador",
            description = "Se sustituye entero: un dato vacío se borra. Las partes, las cláusulas, el aspecto y el evento, si no se envían, se conservan.")
    @ApiResponse(responseCode = "200", description = "El contrato guardado")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "Otra petición lo ha cambiado a la vez")
    @ApiResponse(responseCode = "422", description = "No está en borrador, o se vincula a algo que no existe o es de otra promotora")
    public ContractResponse update(@PathVariable UUID contractId, @Valid @RequestBody UpdateContractRequest request) {
        return mapper.toResponse(updateContract.execute(request.toCommand(contractId, security.currentUserId())));
    }

    @PostMapping("/{contractId}/clone")
    @Operation(summary = "Hacer una copia", description = "Un borrador nuevo con el mismo contenido y vínculos, sin firma ni enlace.")
    @ApiResponse(responseCode = "201", description = "La copia, con su dirección en `Location`")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public ResponseEntity<ContractResponse> copy(@PathVariable UUID contractId) {
        return created(cloneContract.execute(contractId, security.currentUserId()));
    }

    @PutMapping("/{contractId}/link")
    @Operation(summary = "Asignarlo a una producción o a los generales", description = "Hay que indicar una de las dos cosas. Vale en cualquier estado.")
    @ApiResponse(responseCode = "200", description = "El contrato asignado")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "No se ha indicado una sola opción, o la producción no existe o es de otra promotora")
    public ContractResponse assign(@PathVariable UUID contractId, @Valid @RequestBody LinkContractRequest request) {
        return mapper.toResponse(assignContract.assign(contractId, security.currentUserId(), request.showId(), Boolean.TRUE.equals(request.general())));
    }

    @DeleteMapping("/{contractId}/linked-event")
    @Operation(summary = "Quitarle la producción y el evento", description = "Vuelve a estar pendiente de asignar.")
    @ApiResponse(responseCode = "200", description = "El contrato sin asignar")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public ContractResponse unassign(@PathVariable UUID contractId) {
        return mapper.toResponse(assignContract.unassign(contractId, security.currentUserId()));
    }

    private ResponseEntity<ContractResponse> created(Contract contract) {
        return ResponseEntity.created(URI.create("/api/v1/contracts/" + contract.getId())).body(mapper.toResponse(contract));
    }
}
