package com.gresk.modules.artist.infrastructure.web.dto.profile;

import com.gresk.modules.artist.application.command.profile.SaveArtistCommand;
import com.gresk.modules.artist.domain.model.profile.ArtistStatus;
import com.gresk.shared.domain.FileUpload;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/** La ficha de un artista, para darlo de alta o editarla entera. Los de Spotify se rellenan solos al elegirlo en la búsqueda. */
public record SaveArtistRequest(
        @Schema(example = "Mourn") @NotBlank @Size(min = 2, max = 60) String name,
        @Schema(description = "Ciudad de origen", example = "Barcelona") @NotBlank @Size(max = 150) String origin,
        @Schema(example = "[\"INDIE\", \"PUNK\"]") @NotEmpty List<@NotBlank String> genres,
        @NotBlank @Size(max = 600) String bio,
        @Schema(example = "AVAILABLE") @NotNull ArtistStatus status,
        @Schema(description = "Caché en texto libre; se leen las cifras que lleve", example = "800–1.200 €") @Size(max = 100) String fee,
        @Schema(example = "12k en Instagram") @Size(max = 50) String followers,
        @Schema(description = "Etiquetas internas de la promotora") Set<@NotBlank @Size(max = 100) String> tags,
        @Schema(description = "Email, teléfono o como se prefiera; no se puede repetir en la cartera", example = "booking@mourn.example")
        @NotBlank @Size(max = 255) String contact,
        @Size(max = 500) String instagramUrl,
        @Size(max = 500) String spotifyUrl,
        @Size(max = 50) String spotifyArtistId,
        @Size(max = 200) String spotifyName,
        @Size(max = 500) String spotifyImageUrl,
        List<@NotBlank @Size(max = 100) String> spotifyGenres) {

    public SaveArtistCommand toCommand(UUID promoterId, FileUpload photo) {
        return new SaveArtistCommand(promoterId, name, origin, genres, photo, bio, status, fee, followers, tags, contact,
                instagramUrl, spotifyUrl,
                new SaveArtistCommand.SpotifyLink(spotifyArtistId, spotifyName, spotifyImageUrl, spotifyGenres));
    }
}
