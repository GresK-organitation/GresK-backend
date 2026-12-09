package com.gresk.modules.artist.infrastructure.web;

import com.gresk.modules.artist.application.usecase.ArtistExploreProfileUseCase;
import com.gresk.modules.artist.domain.model.ArtistExploreProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/artists/{artistId}/explore-profile")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PROMOTER')")
public class ArtistExploreProfileController {

    private final ArtistExploreProfileUseCase useCase;

    @GetMapping
    public ResponseEntity<ArtistExploreProfile> get(
            @PathVariable String artistId, @AuthenticationPrincipal String promoterId) {
        return ResponseEntity.ok(useCase.get(artistId, promoterId));
    }

    @PutMapping
    public ResponseEntity<ArtistExploreProfile> update(
            @PathVariable String artistId,
            @RequestBody UpdateArtistExploreProfileRequest request,
            @AuthenticationPrincipal String promoterId) {
        ArtistExploreProfile profile = new ArtistExploreProfile(
                request.visible() == null || request.visible(),
                request.city(), request.styleTags(), request.soundsLike());
        return ResponseEntity.ok(useCase.update(artistId, promoterId, profile));
    }
}
