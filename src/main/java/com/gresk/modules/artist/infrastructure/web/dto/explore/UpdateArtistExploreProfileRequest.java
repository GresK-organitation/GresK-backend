package com.gresk.modules.artist.infrastructure.web.dto.explore;

import com.gresk.modules.artist.domain.model.explore.ArtistExploreProfile;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

import java.util.List;

public record UpdateArtistExploreProfileRequest(
        @Schema(description = "Si sale en Explora; si falta, sí") Boolean visible,
        @Schema(description = "Si falta, la de su ficha", example = "Barcelona") @Size(max = 100) String city,
        @Schema(description = "Etiquetas de estilo, 3 como mucho", example = "[\"post-punk\", \"directo sudado\"]")
        List<@Size(max = 30) String> styleTags,
        @Schema(description = "A quién suena, 2 como mucho", example = "[\"Fontaines D.C.\"]") List<@Size(max = 60) String> soundsLike) {

    public ArtistExploreProfile toProfile() {
        return new ArtistExploreProfile(visible == null || visible, city, styleTags, soundsLike);
    }
}
