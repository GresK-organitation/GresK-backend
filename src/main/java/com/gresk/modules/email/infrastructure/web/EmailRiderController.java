package com.gresk.modules.email.infrastructure.web;

import com.gresk.modules.email.application.command.SaveRiderVersionCommand;
import com.gresk.modules.email.application.port.in.ConfirmRiderVersionUseCase;
import com.gresk.modules.email.application.port.in.GetActiveRiderUseCase;
import com.gresk.modules.email.application.port.in.GetRiderVersionUseCase;
import com.gresk.modules.email.application.port.in.ListRiderVersionsUseCase;
import com.gresk.modules.email.application.port.in.SaveRiderVersionUseCase;
import com.gresk.modules.email.infrastructure.web.dto.RiderVersionResponse;
import com.gresk.modules.email.infrastructure.web.dto.SaveRiderVersionRequest;
import com.gresk.modules.email.infrastructure.web.mapper.EmailWebMapper;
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

import java.util.UUID;

/** No se llama RiderController porque ese es el del módulo de riders. */
@RestController
@RequestMapping("/api/v1/promoters/me/events/{eventId}/rider")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Rider recibido por email", description = "Las versiones del rider de un evento que llegan por correo o se escriben a mano")
public class EmailRiderController {

    private final GetActiveRiderUseCase getActive;
    private final ListRiderVersionsUseCase listVersions;
    private final GetRiderVersionUseCase getVersion;
    private final SaveRiderVersionUseCase saveVersion;
    private final ConfirmRiderVersionUseCase confirmVersion;
    private final EmailWebMapper mapper;
    private final SecurityContextService security;

    @GetMapping
    @Operation(summary = "El rider del evento", description = "La última versión que la promotora ha dado por buena.")
    @ApiResponse(responseCode = "200", description = "El rider")
    @ApiResponse(responseCode = "204", description = "Todavía no hay ninguno confirmado")
    @ApiResponse(responseCode = "404", description = "El evento no existe o es de otra promotora")
    public ResponseEntity<RiderVersionResponse> active(@PathVariable UUID eventId) {
        return getActive.execute(eventId, security.currentUserId()).map(mapper::toResponse).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @GetMapping("/versions")
    @Operation(summary = "Todas las versiones", description = "También las que ha propuesto la IA y están sin confirmar. La más reciente primero.")
    @ApiResponse(responseCode = "200", description = "Una página de versiones")
    @ApiResponse(responseCode = "404", description = "El evento no existe o es de otra promotora")
    public PageResponse<RiderVersionResponse> versions(@PathVariable UUID eventId, @RequestParam(defaultValue = "0") int page,
                                                       @Parameter(description = "Hasta 100") @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listVersions.execute(eventId, security.currentUserId(), PageQuery.of(page, size)).map(mapper::toResponse));
    }

    @GetMapping("/versions/{versionId}/diff")
    @Operation(summary = "Qué cambia en una versión", description = "La versión y lo añadido, quitado y cambiado respecto a la anterior.")
    @ApiResponse(responseCode = "200", description = "La versión con sus cambios")
    @ApiResponse(responseCode = "404", description = "El evento o la versión no existe o es de otra promotora")
    public RiderVersionResponse diff(@PathVariable UUID eventId, @PathVariable UUID versionId) {
        return mapper.toResponse(getVersion.execute(eventId, versionId, security.currentUserId()));
    }

    @PostMapping("/versions/{versionId}/confirm")
    @Operation(summary = "Dar por buena una versión que ha propuesto la IA", description = "Repetirlo no cambia nada.")
    @ApiResponse(responseCode = "200", description = "La versión, confirmada")
    @ApiResponse(responseCode = "404", description = "El evento o la versión no existe o es de otra promotora")
    public RiderVersionResponse confirm(@PathVariable UUID eventId, @PathVariable UUID versionId) {
        return mapper.toResponse(confirmVersion.execute(eventId, versionId, security.currentUserId()));
    }

    @PutMapping
    @Operation(summary = "Escribir el rider a mano", description = "Crea una versión nueva, que vale desde ese momento.")
    @ApiResponse(responseCode = "200", description = "La versión nueva")
    @ApiResponse(responseCode = "400", description = "El rider está vacío")
    @ApiResponse(responseCode = "404", description = "El evento no existe o es de otra promotora")
    public RiderVersionResponse save(@PathVariable UUID eventId, @Valid @RequestBody SaveRiderVersionRequest request) {
        return mapper.toResponse(saveVersion.execute(new SaveRiderVersionCommand(eventId, security.currentUserId(), request.riderData(), request.notes())));
    }
}
