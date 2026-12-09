package com.gresk.modules.venue.infrastructure.web;

import com.gresk.modules.venue.application.command.AddCapacityConfigurationCommand;
import com.gresk.modules.venue.application.command.RegisterVenueCommand;
import com.gresk.modules.venue.application.command.UpdateCurfewPolicyCommand;
import com.gresk.modules.venue.application.command.UpdateEvacuationPlanCommand;
import com.gresk.modules.venue.application.command.UpdateLoadingDockSpecCommand;
import com.gresk.modules.venue.application.command.UpdateMunicipalLicenseCommand;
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
import com.gresk.modules.venue.domain.model.valueobject.VerificationStatus;
import org.springframework.security.core.Authentication;
import com.gresk.modules.venue.infrastructure.web.dto.AddCapacityConfigurationRequest;
import com.gresk.modules.venue.infrastructure.web.dto.RegisterVenueRequest;
import com.gresk.modules.venue.infrastructure.web.dto.UpdateCurfewPolicyRequest;
import com.gresk.modules.venue.infrastructure.web.dto.UpdateEvacuationPlanRequest;
import com.gresk.modules.venue.infrastructure.web.dto.UpdateLoadingDockSpecRequest;
import com.gresk.modules.venue.infrastructure.web.dto.UpdateMunicipalLicenseRequest;
import com.gresk.modules.venue.infrastructure.web.dto.VenueResponse;
import com.gresk.modules.venue.infrastructure.web.dto.VenueSearchResultResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

/**
 * Catálogo global de recintos, mantenido por el equipo de Gresk. Cualquier {@code PROMOTER} puede
 * consultarlo, pero la ficha técnica (aforos, curfew, carga/descarga, evacuación, licencias) la
 * gestiona el rol {@code ADMIN}. Lo único que una promotora hace sobre la ficha es proponer un
 * recinto que no exista — queda {@code PENDING_VERIFICATION} y ella puede completarlo hasta que un
 * ADMIN lo verifique — y sus notas privadas, que viven en {@link PromoterVenueProfileController}.
 */
@RestController
@RequestMapping("/api/v1/venues")
@RequiredArgsConstructor
public class VenueController {

    private final RegisterVenueUseCase registerVenueUseCase;
    private final AddCapacityConfigurationUseCase addCapacityConfigurationUseCase;
    private final UpdateCurfewPolicyUseCase updateCurfewPolicyUseCase;
    private final UpdateEvacuationPlanUseCase updateEvacuationPlanUseCase;
    private final UpdateMunicipalLicenseUseCase updateMunicipalLicenseUseCase;
    private final UpdateLoadingDockSpecUseCase updateLoadingDockSpecUseCase;
    private final GetVenueUseCase getVenueUseCase;
    private final VerifyVenueUseCase verifyVenueUseCase;
    private final ListVenuesUseCase listVenuesUseCase;
    private final SearchVenuesUseCase searchVenuesUseCase;
    private final VenueResponseMapper mapper;

    @PostMapping
    @PreAuthorize("hasAnyRole('PROMOTER', 'ADMIN')")
    public ResponseEntity<VenueResponse> register(@AuthenticationPrincipal String requesterId,
                                                   Authentication authentication,
                                                   @Valid @RequestBody RegisterVenueRequest request) {
        var venue = registerVenueUseCase.execute(new RegisterVenueCommand(
                requesterId, isAdmin(authentication), request.name(), request.street(), request.city(), request.country(),
                request.latitude(), request.longitude(), request.externalPlaceId()));
        return ResponseEntity.created(URI.create("/api/v1/venues/" + venue.getId()))
                .body(mapper.toResponse(venue));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('PROMOTER', 'ADMIN')")
    public List<VenueResponse> list(@RequestParam(required = false, defaultValue = "") String q,
                                     @RequestParam(required = false) VerificationStatus status) {
        return listVenuesUseCase.execute(q, status).stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/{venueId}")
    @PreAuthorize("hasAnyRole('PROMOTER', 'ADMIN')")
    public VenueResponse getById(@PathVariable String venueId) {
        return mapper.toResponse(getVenueUseCase.execute(venueId));
    }

    /** Combina el catálogo interno con sugerencias de Google Places para evitar altas duplicadas. */
    @GetMapping("/search")
    @PreAuthorize("hasRole('PROMOTER')")
    public List<VenueSearchResultResponse> search(@RequestParam String q) {
        return searchVenuesUseCase.execute(q).stream()
                .map(r -> new VenueSearchResultResponse(r.existingVenueId(), r.externalPlaceId(), r.name(),
                        r.street(), r.city(), r.country(), r.latitude(), r.longitude(), r.alreadyInCatalog()))
                .toList();
    }

    /** Marca la ficha técnica como revisada por Gresk; a partir de aquí las promotoras ya no pueden editarla. */
    @PostMapping("/{venueId}/verify")
    @PreAuthorize("hasRole('ADMIN')")
    public VenueResponse verify(@AuthenticationPrincipal String adminId, @PathVariable String venueId) {
        return mapper.toResponse(verifyVenueUseCase.execute(venueId, adminId));
    }

    @PostMapping("/{venueId}/capacity-configurations")
    @PreAuthorize("hasAnyRole('PROMOTER', 'ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public VenueResponse addCapacityConfiguration(@AuthenticationPrincipal String requesterId,
                                                   Authentication authentication,
                                                   @PathVariable String venueId,
                                                   @Valid @RequestBody AddCapacityConfigurationRequest request) {
        var command = new AddCapacityConfigurationCommand(
                venueId, request.code(), request.label(), request.layout(), request.maxCapacity(),
                requesterId, isAdmin(authentication));
        return mapper.toResponse(addCapacityConfigurationUseCase.execute(command));
    }

    @PutMapping("/{venueId}/curfew")
    @PreAuthorize("hasAnyRole('PROMOTER', 'ADMIN')")
    public VenueResponse updateCurfew(@AuthenticationPrincipal String requesterId,
                                       Authentication authentication,
                                       @PathVariable String venueId,
                                       @Valid @RequestBody UpdateCurfewPolicyRequest request) {
        var command = new UpdateCurfewPolicyCommand(venueId,
                request.hardCutoff(), request.maxDecibels(), request.restrictedDays(), request.notes(),
                requesterId, isAdmin(authentication));
        return mapper.toResponse(updateCurfewPolicyUseCase.execute(command));
    }

    @PutMapping("/{venueId}/evacuation-plan")
    @PreAuthorize("hasRole('ADMIN')")
    public VenueResponse updateEvacuationPlan(@PathVariable String venueId,
                                               @Valid @RequestBody UpdateEvacuationPlanRequest request) {
        var command = new UpdateEvacuationPlanCommand(venueId,
                request.documentAssetId(), request.certifiedCapacity(), request.lastReviewedAt(), request.reviewedBy());
        return mapper.toResponse(updateEvacuationPlanUseCase.execute(command));
    }

    @PutMapping("/{venueId}/license")
    @PreAuthorize("hasRole('ADMIN')")
    public VenueResponse updateLicense(@PathVariable String venueId,
                                        @Valid @RequestBody UpdateMunicipalLicenseRequest request) {
        var command = new UpdateMunicipalLicenseCommand(venueId, request.licenseNumber(),
                request.type(), request.issuingAuthority(), request.validFrom(), request.validUntil());
        return mapper.toResponse(updateMunicipalLicenseUseCase.execute(command));
    }

    @PutMapping("/{venueId}/loading-dock")
    @PreAuthorize("hasAnyRole('PROMOTER', 'ADMIN')")
    public VenueResponse updateLoadingDock(@AuthenticationPrincipal String requesterId,
                                            Authentication authentication,
                                            @PathVariable String venueId,
                                            @Valid @RequestBody UpdateLoadingDockSpecRequest request) {
        var command = new UpdateLoadingDockSpecCommand(venueId, request.accessHeightMeters(),
                request.accessWidthMeters(), request.maxVehicleWeightKg(), request.windowStart(),
                request.windowEnd(), request.dockCount(), request.notes(),
                requesterId, isAdmin(authentication));
        return mapper.toResponse(updateLoadingDockSpecUseCase.execute(command));
    }

    private static boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}
