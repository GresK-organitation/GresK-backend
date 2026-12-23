package com.gresk.modules.rider.infrastructure.web;

import com.gresk.modules.rider.application.usecase.GetArtistRidersUseCase;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@Tag(name = "Riders", description = "Riders técnicos de la promotora")
@RestController
@RequestMapping("/api/v1/artists/{artistId}/riders")
@RequiredArgsConstructor
public class ArtistRiderController {

    private final GetArtistRidersUseCase listRiders;
    private final RiderResponseMapper mapper;
    private final SecurityContextService security;

    @GetMapping
    @PreAuthorize("hasRole('PROMOTER')")
    @Operation(summary = "Ver los riders de un artista")
    @ApiResponse(responseCode = "200", description = "Los riders, vacío si no tiene")
    @ApiResponse(responseCode = "404", description = "El artista no existe o no es mío")
    public List<RiderResponse> list(@PathVariable UUID artistId) {
        return listRiders.execute(artistId.toString(), security.currentUserId().toString()).stream().map(mapper::toResponse).toList();
    }
}
