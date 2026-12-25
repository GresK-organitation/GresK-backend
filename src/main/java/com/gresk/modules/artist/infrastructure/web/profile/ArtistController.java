package com.gresk.modules.artist.infrastructure.web.profile;

import com.gresk.modules.artist.application.port.in.profile.CreateArtistUseCase;
import com.gresk.modules.artist.application.port.in.profile.DeleteArtistUseCase;
import com.gresk.modules.artist.application.port.in.profile.GetArtistUseCase;
import com.gresk.modules.artist.application.port.in.profile.ListMyArtistsUseCase;
import com.gresk.modules.artist.application.port.in.profile.SearchSpotifyArtistsUseCase;
import com.gresk.modules.artist.application.port.in.profile.UpdateArtistStatusUseCase;
import com.gresk.modules.artist.application.port.in.profile.UpdateArtistUseCase;
import com.gresk.modules.artist.domain.model.profile.Artist;
import com.gresk.modules.artist.infrastructure.web.dto.profile.ArtistResponse;
import com.gresk.modules.artist.infrastructure.web.dto.profile.SaveArtistRequest;
import com.gresk.modules.artist.infrastructure.web.dto.profile.SpotifyArtistSuggestionResponse;
import com.gresk.modules.artist.infrastructure.web.dto.profile.UpdateArtistStatusRequest;
import com.gresk.modules.artist.infrastructure.web.mapper.profile.ArtistWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.web.FileUploads;
import com.gresk.shared.infrastructure.web.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@Tag(name = "Artistas", description = "La cartera de artistas de una promotora")
@RestController
@RequestMapping("/api/v1/artists")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PROMOTER')")
public class ArtistController {

    private static final String NOT_MINE = "No existe o no es mío";

    private final CreateArtistUseCase createArtist;
    private final ListMyArtistsUseCase listMyArtists;
    private final GetArtistUseCase getArtist;
    private final UpdateArtistUseCase updateArtist;
    private final UpdateArtistStatusUseCase updateStatus;
    private final DeleteArtistUseCase deleteArtist;
    private final SearchSpotifyArtistsUseCase searchSpotify;
    private final ArtistWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Dar de alta un artista", description = "La foto es opcional, de 10 MB como mucho.")
    @ApiResponse(responseCode = "201", description = "Creado")
    @ApiResponse(responseCode = "400", description = "Falta algún dato o no es válido")
    @ApiResponse(responseCode = "409", description = "Ya tengo un artista con ese contacto o con ese perfil de Spotify")
    @ApiResponse(responseCode = "422", description = "La foto no es una imagen")
    public ResponseEntity<ArtistResponse> create(@RequestPart("data") @Valid SaveArtistRequest request,
                                                 @RequestPart(value = "image", required = false) MultipartFile image) {
        Artist artist = createArtist.execute(request.toCommand(security.currentUserId(), FileUploads.coverImage(image)));
        return ResponseEntity.created(URI.create("/api/v1/artists/" + artist.getId().value())).body(mapper.toResponse(artist));
    }

    @GetMapping("/me")
    @Operation(summary = "Ver mi cartera", description = "Por orden alfabético, con la actividad de cada artista en summary.")
    @ApiResponse(responseCode = "200", description = "Una página de artistas, vacía si no hay")
    public PageResponse<ArtistResponse> listMine(@RequestParam(defaultValue = "0") int page,
                                                 @Parameter(description = "Hasta 100") @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listMyArtists.execute(security.currentUserId(), PageQuery.of(page, size)).map(mapper::toResponse));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ver la ficha de un artista")
    @ApiResponse(responseCode = "200", description = "La ficha, sin summary")
    @ApiResponse(responseCode = "404", description = NOT_MINE)
    public ArtistResponse get(@PathVariable UUID id) {
        return mapper.toResponse(getArtist.execute(id, security.currentUserId()));
    }

    @PutMapping(path = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Editar la ficha de un artista", description = "Sustituye todos los datos. Sin foto nueva conserva la que tenía.")
    @ApiResponse(responseCode = "200", description = "Guardada")
    @ApiResponse(responseCode = "400", description = "Falta algún dato o no es válido")
    @ApiResponse(responseCode = "404", description = NOT_MINE)
    @ApiResponse(responseCode = "409", description = "Ya tengo otro artista con ese contacto o con ese perfil de Spotify")
    @ApiResponse(responseCode = "422", description = "La foto no es una imagen")
    public ArtistResponse update(@PathVariable UUID id, @RequestPart("data") @Valid SaveArtistRequest request,
                                 @RequestPart(value = "image", required = false) MultipartFile image) {
        return mapper.toResponse(updateArtist.execute(id, request.toCommand(security.currentUserId(), FileUploads.coverImage(image))));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Cambiar el estado de un artista")
    @ApiResponse(responseCode = "200", description = "Cambiado")
    @ApiResponse(responseCode = "400", description = "El estado no existe")
    @ApiResponse(responseCode = "404", description = NOT_MINE)
    public ArtistResponse updateStatus(@PathVariable UUID id, @RequestBody @Valid UpdateArtistStatusRequest request) {
        return mapper.toResponse(updateStatus.execute(id, security.currentUserId(), request.status()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Borrar un artista", description = "Con su EPK, su equipo, sus músicos y sus métricas. No se puede deshacer.")
    @ApiResponse(responseCode = "204", description = "Borrado")
    @ApiResponse(responseCode = "404", description = NOT_MINE)
    public void delete(@PathVariable UUID id) {
        deleteArtist.execute(id, security.currentUserId());
    }

    @GetMapping("/spotify/search")
    @Operation(summary = "Buscar un artista en Spotify", description = "Para vincular su perfil a la ficha.")
    @ApiResponse(responseCode = "200", description = "Hasta 5 resultados; ninguno si Spotify no responde")
    @ApiResponse(responseCode = "400", description = "Falta el nombre")
    public List<SpotifyArtistSuggestionResponse> searchSpotify(@RequestParam @NotBlank @Size(max = 100) String name) {
        return searchSpotify.execute(name).stream().map(SpotifyArtistSuggestionResponse::of).toList();
    }
}
