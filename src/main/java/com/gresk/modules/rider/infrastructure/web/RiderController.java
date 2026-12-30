package com.gresk.modules.rider.infrastructure.web;

import com.gresk.modules.rider.application.command.CreateRiderCommand;
import com.gresk.modules.rider.application.port.in.ArchiveRiderUseCase;
import com.gresk.modules.rider.application.port.in.CloneRiderUseCase;
import com.gresk.modules.rider.application.port.in.CreateRiderUseCase;
import com.gresk.modules.rider.application.port.in.GetRiderUseCase;
import com.gresk.modules.rider.application.port.in.ListRidersUseCase;
import com.gresk.modules.rider.application.port.in.PublishRiderUseCase;
import com.gresk.modules.rider.application.port.in.UpdateRiderUseCase;
import com.gresk.modules.rider.domain.model.Rider;
import com.gresk.modules.rider.infrastructure.web.dto.CreateRiderFromTemplateRequest;
import com.gresk.modules.rider.infrastructure.web.dto.CreateRiderRequest;
import com.gresk.modules.rider.infrastructure.web.dto.RiderResponse;
import com.gresk.modules.rider.infrastructure.web.dto.UpdateRiderRequest;
import com.gresk.modules.rider.infrastructure.web.mapper.RiderWebMapper;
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
@RequestMapping("/api/v1/riders")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Riders", description = "Lo que necesita cada artista para tocar: técnica y hospitalidad")
@RequiredArgsConstructor
public class RiderController {

    private final CreateRiderUseCase createRider;
    private final GetRiderUseCase getRider;
    private final ListRidersUseCase listRiders;
    private final UpdateRiderUseCase updateRider;
    private final PublishRiderUseCase publishRider;
    private final ArchiveRiderUseCase archiveRider;
    private final CloneRiderUseCase cloneRider;
    private final RiderWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping
    @Operation(summary = "Crear un rider en blanco", description = "Queda en borrador.")
    @ApiResponse(responseCode = "201", description = "El rider, con su dirección en `Location`")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "El artista no existe o es de otra promotora")
    public ResponseEntity<RiderResponse> create(@Valid @RequestBody CreateRiderRequest request) {
        return created(createRider.execute(new CreateRiderCommand(security.currentUserId(), request.artistId(), request.name(), null)));
    }

    @PostMapping("/from-template")
    @Operation(summary = "Crear un rider desde una plantilla", description = "Queda en borrador, con los ítems habituales de ese tipo de concierto.")
    @ApiResponse(responseCode = "201", description = "El rider, con su dirección en `Location`")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "El artista no existe o es de otra promotora")
    public ResponseEntity<RiderResponse> createFromTemplate(@Valid @RequestBody CreateRiderFromTemplateRequest request) {
        return created(createRider.execute(
                new CreateRiderCommand(security.currentUserId(), request.artistId(), request.name(), request.template())));
    }

    @GetMapping
    @Operation(summary = "Mis riders", description = "El último actualizado primero, archivados incluidos.")
    @ApiResponse(responseCode = "200", description = "Una página de riders")
    @ApiResponse(responseCode = "400", description = "Página no válida")
    public PageResponse<RiderResponse> list(
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Hasta 100") @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listRiders.execute(security.currentUserId(), null, PageQuery.of(page, size)).map(mapper::toResponse));
    }

    @GetMapping("/{riderId}")
    @Operation(summary = "Un rider")
    @ApiResponse(responseCode = "200", description = "El rider con todos sus ítems")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public RiderResponse getById(@PathVariable UUID riderId) {
        return mapper.toResponse(getRider.execute(riderId, security.currentUserId()));
    }

    @PutMapping("/{riderId}")
    @Operation(summary = "Cambiar los datos generales",
            description = "La prueba de sonido y las notas se sustituyen: vacías, se borran. El nombre, el equipo, las medidas y el plano, si no se envían, se conservan.")
    @ApiResponse(responseCode = "200", description = "El rider actualizado")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "Otra petición lo ha cambiado a la vez")
    public RiderResponse update(@PathVariable UUID riderId, @Valid @RequestBody UpdateRiderRequest request) {
        return mapper.toResponse(updateRider.execute(request.toCommand(riderId, security.currentUserId())));
    }

    @PostMapping("/{riderId}/publish")
    @Operation(summary = "Darlo por listo", description = "Desde entonces se puede vincular a un concierto.")
    @ApiResponse(responseCode = "200", description = "El rider, en `PUBLISHED`")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "Ya estaba listo")
    @ApiResponse(responseCode = "422", description = "No tiene ítems, o pide algo técnico y faltan las medidas del escenario")
    public RiderResponse publish(@PathVariable UUID riderId) {
        return mapper.toResponse(publishRider.execute(riderId, security.currentUserId()));
    }

    @PostMapping("/{riderId}/clone")
    @Operation(summary = "Hacer una copia", description = "Un borrador nuevo que pide lo mismo, sin nada resuelto ni compartido.")
    @ApiResponse(responseCode = "201", description = "La copia, con su dirección en `Location`")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public ResponseEntity<RiderResponse> copy(@PathVariable UUID riderId) {
        return created(cloneRider.execute(riderId, security.currentUserId()));
    }

    @PostMapping("/{riderId}/archive")
    @Operation(summary = "Archivar", description = "Los checklists que lo usan siguen funcionando, pero no se puede vincular a más conciertos.")
    @ApiResponse(responseCode = "200", description = "El rider archivado")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public RiderResponse archive(@PathVariable UUID riderId) {
        return mapper.toResponse(archiveRider.execute(riderId, security.currentUserId(), true));
    }

    @PostMapping("/{riderId}/restore")
    @Operation(summary = "Recuperar un rider archivado")
    @ApiResponse(responseCode = "200", description = "El rider recuperado")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public RiderResponse restore(@PathVariable UUID riderId) {
        return mapper.toResponse(archiveRider.execute(riderId, security.currentUserId(), false));
    }

    private ResponseEntity<RiderResponse> created(Rider rider) {
        return ResponseEntity.created(URI.create("/api/v1/riders/" + rider.getId())).body(mapper.toResponse(rider));
    }
}
