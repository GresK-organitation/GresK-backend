package com.gresk.modules.logistics.infrastructure.web;

import com.gresk.modules.logistics.application.port.in.CreateItineraryUseCase;
import com.gresk.modules.logistics.application.port.in.GetItineraryByTourUseCase;
import com.gresk.modules.logistics.application.port.in.UpdateItinerarySegmentsUseCase;
import com.gresk.modules.logistics.infrastructure.web.dto.CreateItineraryRequest;
import com.gresk.modules.logistics.infrastructure.web.dto.ItineraryResponse;
import com.gresk.modules.logistics.infrastructure.web.dto.UpdateItinerarySegmentsRequest;
import com.gresk.modules.logistics.infrastructure.web.mapper.ItineraryWebMapper;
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
@RequestMapping("/api/v1/logistics/itineraries")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Logística: itinerario", description = "Los vuelos, trenes y traslados de una gira")
@RequiredArgsConstructor
public class ItineraryController {

    private final CreateItineraryUseCase createItinerary;
    private final GetItineraryByTourUseCase getItinerary;
    private final UpdateItinerarySegmentsUseCase updateSegments;
    private final ItineraryWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping
    @Operation(summary = "Crear el itinerario de una gira", description = "Empieza sin trayectos.")
    @ApiResponse(responseCode = "201", description = "El itinerario, con su dirección en `Location`")
    @ApiResponse(responseCode = "404", description = "La gira no existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "La gira ya tiene uno")
    public ResponseEntity<ItineraryResponse> create(@Valid @RequestBody CreateItineraryRequest request) {
        ItineraryResponse itinerary = mapper.toResponse(createItinerary.execute(request.tourId(), security.currentUserId()));
        return ResponseEntity.created(URI.create("/api/v1/logistics/itineraries/by-tour/" + itinerary.tourId())).body(itinerary);
    }

    @GetMapping("/by-tour/{tourId}")
    @Operation(summary = "El itinerario de una gira", description = "Por hora de salida.")
    @ApiResponse(responseCode = "200", description = "El itinerario")
    @ApiResponse(responseCode = "404", description = "La gira aún no tiene, no existe o es de otra promotora")
    public ItineraryResponse getByTour(@PathVariable UUID tourId) {
        return mapper.toResponse(getItinerary.execute(tourId, security.currentUserId()));
    }

    @PutMapping("/{id}/segments")
    @Operation(summary = "Sustituir todos los trayectos")
    @ApiResponse(responseCode = "200", description = "El itinerario actualizado")
    @ApiResponse(responseCode = "400", description = "Datos no válidos, o un trayecto llega antes de salir")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "Otra petición lo ha cambiado a la vez, o un `id` es de otro itinerario")
    @ApiResponse(responseCode = "422", description = "Hay un trayecto repetido")
    public ItineraryResponse updateSegments(@PathVariable UUID id, @Valid @RequestBody UpdateItinerarySegmentsRequest request) {
        return mapper.toResponse(updateSegments.execute(id, security.currentUserId(), request.toSegments()));
    }
}
