package com.gresk.modules.venue.infrastructure.web;

import com.gresk.modules.venue.application.port.in.AddCapacityConfigurationUseCase;
import com.gresk.modules.venue.application.port.in.GetVenueUseCase;
import com.gresk.modules.venue.application.port.in.ListVenuesUseCase;
import com.gresk.modules.venue.application.port.in.RegisterVenueUseCase;
import com.gresk.modules.venue.application.port.in.SearchVenuesUseCase;
import com.gresk.modules.venue.application.port.in.UpdateCurfewPolicyUseCase;
import com.gresk.modules.venue.application.port.in.UpdateEvacuationPlanUseCase;
import com.gresk.modules.venue.application.port.in.UpdateLoadingDockSpecUseCase;
import com.gresk.modules.venue.application.port.in.UpdateMunicipalLicenseUseCase;
import com.gresk.modules.venue.application.port.in.VerifyVenueUseCase;
import com.gresk.modules.venue.application.query.ListVenuesQuery;
import com.gresk.modules.venue.domain.model.VenueEditor;
import com.gresk.modules.venue.domain.model.valueobject.VerificationStatus;
import com.gresk.modules.venue.infrastructure.web.dto.AddCapacityConfigurationRequest;
import com.gresk.modules.venue.infrastructure.web.dto.RegisterVenueRequest;
import com.gresk.modules.venue.infrastructure.web.dto.UpdateCurfewPolicyRequest;
import com.gresk.modules.venue.infrastructure.web.dto.UpdateEvacuationPlanRequest;
import com.gresk.modules.venue.infrastructure.web.dto.UpdateLoadingDockSpecRequest;
import com.gresk.modules.venue.infrastructure.web.dto.UpdateMunicipalLicenseRequest;
import com.gresk.modules.venue.infrastructure.web.dto.VenueResponse;
import com.gresk.modules.venue.infrastructure.web.dto.VenueSearchResultResponse;
import com.gresk.modules.venue.infrastructure.web.dto.VenueSummaryResponse;
import com.gresk.modules.venue.infrastructure.web.mapper.VenueWebMapper;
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
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

/** El catálogo es común: una sala ajena no se oculta, así que editarla sin permiso responde 403 y no 404. */
@RestController
@RequestMapping("/api/v1/venues")
@PreAuthorize("hasAnyRole('PROMOTER', 'ADMIN')")
@Tag(name = "Salas", description = "Catálogo común de salas y su ficha técnica, que mantiene el equipo de Gresk")
@RequiredArgsConstructor
public class VenueController {

    private final RegisterVenueUseCase registerVenue;
    private final AddCapacityConfigurationUseCase addCapacityConfiguration;
    private final UpdateCurfewPolicyUseCase updateCurfewPolicy;
    private final UpdateEvacuationPlanUseCase updateEvacuationPlan;
    private final UpdateMunicipalLicenseUseCase updateMunicipalLicense;
    private final UpdateLoadingDockSpecUseCase updateLoadingDockSpec;
    private final GetVenueUseCase getVenue;
    private final VerifyVenueUseCase verifyVenue;
    private final ListVenuesUseCase listVenues;
    private final SearchVenuesUseCase searchVenues;
    private final VenueWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping
    @Operation(summary = "Dar de alta una sala", description = """
            Si la da de alta una promotora queda pendiente de verificar y ella puede completar su ficha hasta entonces. \
            Si el sitio de Google Places ya está en el catálogo, devuelve esa sala en vez de crear otra.""")
    @ApiResponse(responseCode = "201", description = "La sala, con su dirección en `Location`")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    public ResponseEntity<VenueResponse> register(@Valid @RequestBody RegisterVenueRequest request, Authentication caller) {
        VenueResponse venue = mapper.toResponse(registerVenue.execute(request.toCommand(editor(caller))));
        return ResponseEntity.created(URI.create("/api/v1/venues/" + venue.id())).body(venue);
    }

    @GetMapping
    @Operation(summary = "Catálogo de salas", description = "En orden alfabético.")
    @ApiResponse(responseCode = "200", description = "Una página de salas")
    @ApiResponse(responseCode = "400", description = "Página no válida")
    public PageResponse<VenueResponse> list(
            @Parameter(description = "Parte del nombre o de la ciudad") @RequestParam(defaultValue = "") String q,
            @Parameter(description = "Solo las que estén en este estado") @RequestParam(required = false) VerificationStatus status,
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Hasta 100") @RequestParam(defaultValue = "20") int size) {
        var query = new ListVenuesQuery(q, status, PageQuery.of(page, size));
        return PageResponse.of(listVenues.execute(query).map(mapper::toResponse));
    }

    @GetMapping("/{venueId}")
    @Operation(summary = "Ficha de una sala")
    @ApiResponse(responseCode = "200", description = "La ficha")
    @ApiResponse(responseCode = "404", description = "No existe")
    public VenueResponse getById(@PathVariable UUID venueId) {
        return mapper.toResponse(getVenue.execute(venueId));
    }

    @GetMapping("/{venueId}/summary")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Nombre y dirección de una sala", description = "Para enseñarla a un fan, por ejemplo en la recomendación de un creador.")
    @ApiResponse(responseCode = "200", description = "Lo básico de la sala")
    @ApiResponse(responseCode = "404", description = "No existe")
    public VenueSummaryResponse getSummary(@PathVariable UUID venueId) {
        return VenueSummaryResponse.from(getVenue.execute(venueId));
    }

    @GetMapping("/search")
    @PreAuthorize("hasRole('PROMOTER')")
    @Operation(summary = "Buscar una sala para darla de alta", description = """
            Hasta 20 salas del catálogo y, detrás, sitios de Google Places que aún no están en él. \
            Si Google no responde, solo las del catálogo.""")
    @ApiResponse(responseCode = "200", description = "Las sugerencias")
    public List<VenueSearchResultResponse> search(@RequestParam String q) {
        return searchVenues.execute(q).stream().map(VenueSearchResultResponse::from).toList();
    }

    @PostMapping("/{venueId}/verify")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Verificar una sala", description = "Desde entonces solo el equipo de Gresk puede cambiar su ficha.")
    @ApiResponse(responseCode = "200", description = "La ficha, ya verificada")
    @ApiResponse(responseCode = "404", description = "No existe")
    public VenueResponse verify(@PathVariable UUID venueId) {
        return mapper.toResponse(verifyVenue.execute(venueId, security.currentUserId()));
    }

    @PostMapping("/{venueId}/capacity-configurations")
    @Operation(summary = "Añadir un aforo", description = "Una forma de montar la sala: de pie, sentada, solo la pista...")
    @ApiResponse(responseCode = "201", description = "La ficha con el aforo nuevo")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "403", description = "La ficha ya solo la edita el equipo de Gresk")
    @ApiResponse(responseCode = "404", description = "No existe la sala")
    @ApiResponse(responseCode = "409", description = "Ya hay un aforo con ese código")
    public ResponseEntity<VenueResponse> addCapacityConfiguration(@PathVariable UUID venueId, Authentication caller,
                                                                  @Valid @RequestBody AddCapacityConfigurationRequest request) {
        var venue = addCapacityConfiguration.execute(request.toCommand(venueId, editor(caller)));
        return ResponseEntity.created(URI.create("/api/v1/venues/" + venueId)).body(mapper.toResponse(venue));
    }

    @PutMapping("/{venueId}/curfew")
    @Operation(summary = "Cambiar la hora límite y el ruido máximo")
    @ApiResponse(responseCode = "200", description = "La ficha actualizada")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "403", description = "La ficha ya solo la edita el equipo de Gresk")
    @ApiResponse(responseCode = "404", description = "No existe la sala")
    public VenueResponse updateCurfew(@PathVariable UUID venueId, Authentication caller,
                                      @Valid @RequestBody UpdateCurfewPolicyRequest request) {
        return mapper.toResponse(updateCurfewPolicy.execute(request.toCommand(venueId, editor(caller))));
    }

    @PutMapping("/{venueId}/evacuation-plan")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Cambiar el plan de evacuación")
    @ApiResponse(responseCode = "200", description = "La ficha actualizada")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "No existe la sala")
    public VenueResponse updateEvacuationPlan(@PathVariable UUID venueId, @Valid @RequestBody UpdateEvacuationPlanRequest request) {
        return mapper.toResponse(updateEvacuationPlan.execute(request.toCommand(venueId)));
    }

    @PutMapping("/{venueId}/license")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Guardar una licencia", description = "Sustituye la que hubiera del mismo tipo.")
    @ApiResponse(responseCode = "200", description = "La ficha actualizada")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "No existe la sala")
    public VenueResponse updateLicense(@PathVariable UUID venueId, @Valid @RequestBody UpdateMunicipalLicenseRequest request) {
        return mapper.toResponse(updateMunicipalLicense.execute(request.toCommand(venueId)));
    }

    @PutMapping("/{venueId}/loading-dock")
    @Operation(summary = "Cambiar los datos de carga y descarga")
    @ApiResponse(responseCode = "200", description = "La ficha actualizada")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "403", description = "La ficha ya solo la edita el equipo de Gresk")
    @ApiResponse(responseCode = "404", description = "No existe la sala")
    public VenueResponse updateLoadingDock(@PathVariable UUID venueId, Authentication caller,
                                           @Valid @RequestBody UpdateLoadingDockSpecRequest request) {
        return mapper.toResponse(updateLoadingDockSpec.execute(request.toCommand(venueId, editor(caller))));
    }

    private VenueEditor editor(Authentication caller) {
        boolean admin = caller.getAuthorities().stream().anyMatch(role -> role.getAuthority().equals("ROLE_ADMIN"));
        return new VenueEditor(security.currentUserId(), admin);
    }
}
