package com.gresk.modules.logistics.infrastructure.web;

import com.gresk.modules.logistics.application.port.in.CreateTravelPartyUseCase;
import com.gresk.modules.logistics.application.port.in.GetTravelPartyByTourUseCase;
import com.gresk.modules.logistics.application.port.in.UpdateTravelPartyMembersUseCase;
import com.gresk.modules.logistics.infrastructure.web.dto.CreateTravelPartyRequest;
import com.gresk.modules.logistics.infrastructure.web.dto.TravelPartyResponse;
import com.gresk.modules.logistics.infrastructure.web.dto.UpdateTravelPartyMembersRequest;
import com.gresk.modules.logistics.infrastructure.web.mapper.TravelPartyWebMapper;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import io.swagger.v3.oas.annotations.Operation;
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
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/logistics/travel-parties")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Logística: grupo de viaje", description = "Quién va de gira y qué necesita")
@RequiredArgsConstructor
public class TravelPartyController {

    private final CreateTravelPartyUseCase createTravelParty;
    private final GetTravelPartyByTourUseCase getTravelParty;
    private final UpdateTravelPartyMembersUseCase updateMembers;
    private final TravelPartyWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping
    @Operation(summary = "Crear el grupo de viaje de una gira", description = "Empieza vacío.")
    @ApiResponse(responseCode = "201", description = "El grupo, con su dirección en `Location`")
    @ApiResponse(responseCode = "404", description = "La gira no existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "La gira ya tiene uno")
    public ResponseEntity<TravelPartyResponse> create(@Valid @RequestBody CreateTravelPartyRequest request) {
        TravelPartyResponse travelParty = mapper.toResponse(createTravelParty.execute(request.tourId(), security.currentUserId()));
        return ResponseEntity.created(URI.create("/api/v1/logistics/travel-parties/by-tour/" + travelParty.tourId())).body(travelParty);
    }

    @GetMapping("/by-tour/{tourId}")
    @Operation(summary = "El grupo de viaje de una gira")
    @ApiResponse(responseCode = "200", description = "El grupo")
    @ApiResponse(responseCode = "404", description = "La gira aún no tiene, no existe o es de otra promotora")
    public TravelPartyResponse getByTour(@PathVariable UUID tourId) {
        return mapper.toResponse(getTravelParty.execute(tourId, security.currentUserId()));
    }

    @PutMapping("/{id}/members")
    @Operation(summary = "Sustituir a todo el grupo", description = "Quien se envía con su `id` sigue en sus viajes y en su habitación.")
    @ApiResponse(responseCode = "200", description = "El grupo actualizado")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "Otra petición lo ha cambiado a la vez, o un `id` es de otro grupo")
    @ApiResponse(responseCode = "422", description = "Una persona está dos veces")
    public TravelPartyResponse updateMembers(@PathVariable UUID id, @Valid @RequestBody UpdateTravelPartyMembersRequest request) {
        return mapper.toResponse(updateMembers.execute(id, security.currentUserId(), request.toMembers()));
    }
}
