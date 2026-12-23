package com.gresk.modules.artist.infrastructure.web.profile;

import com.gresk.modules.artist.application.command.profile.CreateArtistCommand;
import com.gresk.modules.artist.application.port.in.profile.CreateArtistUseCase;
import com.gresk.modules.artist.application.port.in.profile.DeleteArtistUseCase;
import com.gresk.modules.artist.application.port.in.profile.GetArtistByIdUseCase;
import com.gresk.modules.artist.application.port.in.profile.GetArtistSummariesUseCase;
import com.gresk.modules.artist.application.port.in.profile.GetArtistsByPromoterUseCase;
import com.gresk.modules.artist.application.port.in.profile.SearchSpotifyArtistsUseCase;
import com.gresk.modules.artist.application.port.in.profile.UpdateArtistStatusUseCase;
import com.gresk.modules.artist.domain.model.profile.Artist;
import com.gresk.modules.artist.domain.model.profile.ArtistSummary;
import com.gresk.modules.artist.domain.model.profile.SpotifyArtistSuggestion;
import com.gresk.modules.artist.infrastructure.web.dto.profile.ArtistResponse;
import com.gresk.modules.artist.infrastructure.web.dto.profile.CreateArtistRequest;
import com.gresk.modules.artist.infrastructure.web.dto.profile.UpdateArtistStatusRequest;
import com.gresk.modules.artist.infrastructure.web.mapper.profile.ArtistWebMapper;
import com.gresk.shared.infrastructure.web.FileUploads;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/artists")
@RequiredArgsConstructor
public class ArtistController {

    private final CreateArtistUseCase          createArtistUseCase;
    private final GetArtistsByPromoterUseCase  getArtistsByPromoterUseCase;
    private final GetArtistByIdUseCase         getArtistByIdUseCase;
    private final DeleteArtistUseCase          deleteArtistUseCase;
    private final GetArtistSummariesUseCase    getArtistSummariesUseCase;
    private final UpdateArtistStatusUseCase    updateArtistStatusUseCase;
    private final SearchSpotifyArtistsUseCase  searchSpotifyArtistsUseCase;
    private final ArtistWebMapper      mapper;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<ArtistResponse> create(
            @RequestPart("data") @Valid CreateArtistRequest request,
            @RequestPart(value = "image", required = false) MultipartFile image,
            @AuthenticationPrincipal String promoterId) {

        CreateArtistCommand command = new CreateArtistCommand(
                promoterId,
                request.name(),
                request.origin(),
                request.genres(),
                FileUploads.coverImage(image),
                request.bio(),
                request.status(),
                request.fee(),
                request.followers(),
                request.tags(),
                request.contact(),
                request.instagramUrl(),
                request.spotifyUrl(),
                request.spotifyArtistId(),
                request.spotifyName(),
                request.spotifyImageUrl(),
                request.spotifyGenres()
        );

        Artist artist = createArtistUseCase.execute(command);
        ArtistResponse response = mapper.toResponse(artist);

        return ResponseEntity
                .created(URI.create("/api/v1/artists/" + artist.getId().value()))
                .body(response);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<List<ArtistResponse>> listMyArtists(
            @AuthenticationPrincipal String promoterId) {

        var summaries = getArtistSummariesUseCase.execute(promoterId);

        List<ArtistResponse> artists = getArtistsByPromoterUseCase
                .execute(promoterId)
                .stream()
                .map(artist -> mapper.toResponse(
                        artist,
                        summaries.getOrDefault(artist.getId().value().toString(), ArtistSummary.empty())))
                .toList();

        return ResponseEntity.ok(artists);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<ArtistResponse> getById(
            @PathVariable String id,
            @AuthenticationPrincipal String promoterId) {

        return ResponseEntity.ok(
                mapper.toResponse(getArtistByIdUseCase.execute(id, promoterId))
        );
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<ArtistResponse> updateStatus(
            @PathVariable String id,
            @RequestBody @Valid UpdateArtistStatusRequest request,
            @AuthenticationPrincipal String promoterId) {

        Artist artist = updateArtistStatusUseCase.execute(id, promoterId, request.status());
        return ResponseEntity.ok(mapper.toResponse(artist));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<Void> delete(
            @PathVariable String id,
            @AuthenticationPrincipal String promoterId) {

        deleteArtistUseCase.execute(id, promoterId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Busca artistas en Spotify por nombre para que el promotor pueda vincular
     * su artista de GresK con el perfil correcto de Spotify.
     * Devuelve los top 5 resultados con id, nombre, imagen y géneros.
     */
    @GetMapping("/spotify/search")
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<List<SpotifyArtistSuggestion>> searchSpotifyArtist(
            @RequestParam String name) {

        return ResponseEntity.ok(searchSpotifyArtistsUseCase.execute(name));
    }

}
