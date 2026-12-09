package com.gresk.modules.venue.infrastructure.web;

import com.gresk.modules.venue.application.command.UpsertPromoterVenueProfileCommand;
import com.gresk.modules.venue.application.port.in.GetPromoterVenueProfileUseCase;
import com.gresk.modules.venue.application.port.in.UpsertPromoterVenueProfileUseCase;
import com.gresk.modules.venue.domain.model.PromoterVenueProfile;
import com.gresk.modules.venue.infrastructure.web.dto.PromoterVenueProfileResponse;
import com.gresk.modules.venue.infrastructure.web.dto.UpsertPromoterVenueProfileRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Perfil privado de un promotor sobre un recinto del catálogo global: notas y contacto propios.
 * A diferencia de {@code VenueController}, aquí sí hay ownership estricto — {@code promoterId}
 * siempre viene del principal autenticado, nunca del cliente, así que un promotor solo puede
 * ver/editar su propio perfil sobre un venue.
 */
@RestController
@RequestMapping("/api/v1/venues/{venueId}/profile")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PROMOTER')")
public class PromoterVenueProfileController {

    private final GetPromoterVenueProfileUseCase getProfileUseCase;
    private final UpsertPromoterVenueProfileUseCase upsertProfileUseCase;

    @GetMapping
    public PromoterVenueProfileResponse get(@AuthenticationPrincipal String promoterId, @PathVariable String venueId) {
        return toResponse(getProfileUseCase.execute(promoterId, venueId));
    }

    @PutMapping
    public PromoterVenueProfileResponse upsert(@AuthenticationPrincipal String promoterId, @PathVariable String venueId,
                                                @Valid @RequestBody UpsertPromoterVenueProfileRequest request) {
        var command = new UpsertPromoterVenueProfileCommand(promoterId, venueId, request.contactName(),
                request.contactPhone(), request.contactEmail(), request.internalNotes(), request.tags());
        return toResponse(upsertProfileUseCase.execute(command));
    }

    private PromoterVenueProfileResponse toResponse(PromoterVenueProfile p) {
        return new PromoterVenueProfileResponse(p.getId().value().toString(), p.getVenueId().toString(),
                p.getContactName(), p.getContactPhone(), p.getContactEmail(), p.getInternalNotes(), p.getTags(),
                p.getCreatedAt(), p.getUpdatedAt());
    }
}
