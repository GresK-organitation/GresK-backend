package com.gresk.modules.artist.infrastructure.web.explore;

import com.gresk.modules.artist.application.port.in.explore.GetArtistExploreProfileUseCase;
import com.gresk.modules.artist.application.port.in.explore.UpdateArtistExploreProfileUseCase;
import com.gresk.modules.artist.infrastructure.web.dto.explore.ArtistExploreProfileResponse;
import com.gresk.modules.artist.infrastructure.web.dto.explore.UpdateArtistExploreProfileRequest;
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

@Tag(name = "Artistas en Explora", description = "Cómo se presenta un artista a los fans en Explora")
@RestController
@RequestMapping("/api/v1/artists/{artistId}/explore-profile")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PROMOTER')")
public class ArtistExploreProfileController {

    private static final String NOT_MINE = "El artista no existe o no es mío";

    private final GetArtistExploreProfileUseCase getProfile;
    private final UpdateArtistExploreProfileUseCase updateProfile;
    private final SecurityContextService security;

    @GetMapping
    @Operation(summary = "Ver cómo sale el artista en Explora")
    @ApiResponse(responseCode = "200", description = "Los datos, por defecto si nunca se han editado")
    @ApiResponse(responseCode = "404", description = NOT_MINE)
    public ArtistExploreProfileResponse get(@PathVariable UUID artistId) {
        return ArtistExploreProfileResponse.of(getProfile.execute(artistId, security.currentUserId()));
    }

    @PutMapping
    @Operation(summary = "Cambiar cómo sale el artista en Explora")
    @ApiResponse(responseCode = "200", description = "Guardado")
    @ApiResponse(responseCode = "400", description = "Algún texto es demasiado largo")
    @ApiResponse(responseCode = "404", description = NOT_MINE)
    @ApiResponse(responseCode = "422", description = "Demasiadas etiquetas o referencias, o alguna lleva comas")
    public ArtistExploreProfileResponse update(@PathVariable UUID artistId,
                                               @RequestBody @Valid UpdateArtistExploreProfileRequest request) {
        return ArtistExploreProfileResponse.of(updateProfile.execute(artistId, security.currentUserId(), request.toProfile()));
    }
}
