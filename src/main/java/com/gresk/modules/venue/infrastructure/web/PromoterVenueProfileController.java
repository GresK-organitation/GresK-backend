package com.gresk.modules.venue.infrastructure.web;

import com.gresk.modules.venue.application.port.in.GetPromoterVenueProfileUseCase;
import com.gresk.modules.venue.application.port.in.UpsertPromoterVenueProfileUseCase;
import com.gresk.modules.venue.infrastructure.web.dto.PromoterVenueProfileResponse;
import com.gresk.modules.venue.infrastructure.web.dto.UpsertPromoterVenueProfileRequest;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/venues/{venueId}/profile")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Mis notas de una sala", description = "Contacto, notas y etiquetas que solo ve la promotora que las escribe")
@RequiredArgsConstructor
public class PromoterVenueProfileController {

    private final GetPromoterVenueProfileUseCase getProfile;
    private final UpsertPromoterVenueProfileUseCase upsertProfile;
    private final SecurityContextService security;

    @GetMapping
    @Operation(summary = "Mis notas de una sala")
    @ApiResponse(responseCode = "200", description = "Las notas")
    @ApiResponse(responseCode = "404", description = "Aún no he escrito ninguna")
    public PromoterVenueProfileResponse get(@PathVariable UUID venueId) {
        return PromoterVenueProfileResponse.from(getProfile.execute(security.currentUserId(), venueId));
    }

    @PutMapping
    @Operation(summary = "Guardar mis notas de una sala", description = "Sustituye todas las que hubiera.")
    @ApiResponse(responseCode = "200", description = "Las notas guardadas")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "No existe la sala")
    public PromoterVenueProfileResponse upsert(@PathVariable UUID venueId, @Valid @RequestBody UpsertPromoterVenueProfileRequest request) {
        return PromoterVenueProfileResponse.from(upsertProfile.execute(request.toCommand(security.currentUserId(), venueId)));
    }
}
