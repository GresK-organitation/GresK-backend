package com.gresk.modules.logistics.infrastructure.web;

import com.gresk.modules.logistics.application.port.in.ChangeTourStatusUseCase;
import com.gresk.modules.logistics.application.port.in.CreateTourUseCase;
import com.gresk.modules.logistics.application.port.in.GetTourUseCase;
import com.gresk.modules.logistics.application.port.in.ListToursUseCase;
import com.gresk.modules.logistics.application.port.in.UpdateTourDetailsUseCase;
import com.gresk.modules.logistics.application.port.in.UpdateTourLegsUseCase;
import com.gresk.modules.logistics.application.port.in.UpdateTourReferenceDataUseCase;
import com.gresk.modules.logistics.domain.model.TourStatus;
import com.gresk.modules.logistics.infrastructure.web.dto.ChangeTourStatusRequest;
import com.gresk.modules.logistics.infrastructure.web.dto.CreateTourRequest;
import com.gresk.modules.logistics.infrastructure.web.dto.TourResponse;
import com.gresk.modules.logistics.infrastructure.web.dto.UpdateTourDetailsRequest;
import com.gresk.modules.logistics.infrastructure.web.dto.UpdateTourLegsRequest;
import com.gresk.modules.logistics.infrastructure.web.dto.UpdateTourReferenceDataRequest;
import com.gresk.modules.logistics.infrastructure.web.mapper.TourWebMapper;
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
import org.springframework.web.bind.annotation.PatchMapping;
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
@RequestMapping("/api/v1/logistics/tours")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Logística: giras", description = "Las giras de la promotora, sus fechas, sus contactos y el libro de gira")
@RequiredArgsConstructor
public class TourController {

    private final CreateTourUseCase createTour;
    private final GetTourUseCase getTour;
    private final ListToursUseCase listTours;
    private final UpdateTourDetailsUseCase updateDetails;
    private final UpdateTourLegsUseCase updateLegs;
    private final UpdateTourReferenceDataUseCase updateReferenceData;
    private final ChangeTourStatusUseCase changeStatus;
    private final TourWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping
    @Operation(summary = "Crear una gira", description = "Queda en `PLANNED`.")
    @ApiResponse(responseCode = "201", description = "La gira, con su dirección en `Location`")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "El artista no existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "Termina antes de empezar")
    public ResponseEntity<TourResponse> create(@Valid @RequestBody CreateTourRequest request) {
        TourResponse tour = mapper.toResponse(createTour.execute(security.currentUserId(), request.artistId(), request.details(), request.toLegs()));
        return ResponseEntity.created(URI.create("/api/v1/logistics/tours/" + tour.id())).body(tour);
    }

    @GetMapping
    @Operation(summary = "Mis giras", description = "La que empieza más tarde, primero.")
    @ApiResponse(responseCode = "200", description = "Una página de giras")
    @ApiResponse(responseCode = "400", description = "Página o estado no válidos")
    public PageResponse<TourResponse> list(
            @Parameter(description = "Si falta, todas") @RequestParam(required = false) TourStatus status,
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Hasta 100") @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listTours.execute(security.currentUserId(), status, PageQuery.of(page, size)).map(mapper::toResponse));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Una gira")
    @ApiResponse(responseCode = "200", description = "La gira")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public TourResponse get(@PathVariable UUID id) {
        return mapper.toResponse(getTour.execute(id, security.currentUserId()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Cambiar el nombre, las fechas y las notas")
    @ApiResponse(responseCode = "200", description = "La gira actualizada")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "Otra petición la ha cambiado a la vez")
    @ApiResponse(responseCode = "422", description = "Termina antes de empezar, o ya está terminada o cancelada")
    public TourResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateTourDetailsRequest request) {
        return mapper.toResponse(updateDetails.execute(id, security.currentUserId(), request.details()));
    }

    @PutMapping("/{id}/legs")
    @Operation(summary = "Sustituir las fechas de la gira")
    @ApiResponse(responseCode = "200", description = "La gira actualizada")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "Otra petición la ha cambiado a la vez")
    public TourResponse updateLegs(@PathVariable UUID id, @Valid @RequestBody UpdateTourLegsRequest request) {
        return mapper.toResponse(updateLegs.execute(id, security.currentUserId(), request.toLegs()));
    }

    @PutMapping("/{id}/reference-data")
    @Operation(summary = "Sustituir los contactos de emergencia y los sitios de interés")
    @ApiResponse(responseCode = "200", description = "La gira actualizada")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "Otra petición la ha cambiado a la vez")
    public TourResponse updateReferenceData(@PathVariable UUID id, @Valid @RequestBody UpdateTourReferenceDataRequest request) {
        return mapper.toResponse(updateReferenceData.execute(id, security.currentUserId(), request.toContacts(), request.toPlaces()));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Poner en marcha, terminar o cancelar una gira",
            description = "De `PLANNED` a `ACTIVE`, de `ACTIVE` a `COMPLETED`, y de cualquiera de las dos a `CANCELLED`.")
    @ApiResponse(responseCode = "200", description = "La gira en su nuevo estado")
    @ApiResponse(responseCode = "400", description = "Estado no válido")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "Otra petición la ha cambiado a la vez")
    @ApiResponse(responseCode = "422", description = "Desde su estado no se puede pasar a ese")
    public TourResponse changeStatus(@PathVariable UUID id, @Valid @RequestBody ChangeTourStatusRequest request) {
        return mapper.toResponse(changeStatus.execute(id, security.currentUserId(), request.targetStatus(), request.reason()));
    }
}
