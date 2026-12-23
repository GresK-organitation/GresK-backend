package com.gresk.modules.discovery.infrastructure.web;

import com.gresk.modules.discovery.application.port.in.search.GetArtistDiscoveryDetailUseCase;
import com.gresk.modules.discovery.application.port.in.search.SearchDiscoveryArtistsUseCase;
import com.gresk.modules.discovery.domain.model.profile.SizeTier;
import com.gresk.modules.discovery.domain.model.search.DiscoveryFilters;
import com.gresk.modules.discovery.domain.model.search.DiscoverySortOption;
import com.gresk.modules.discovery.domain.model.search.LiveFilter;
import com.gresk.modules.discovery.infrastructure.web.dto.ArtistDiscoveryDetailResponse;
import com.gresk.modules.discovery.infrastructure.web.dto.DiscoveryArtistSummaryResponse;
import com.gresk.modules.discovery.infrastructure.web.mapper.DiscoveryWebMapper;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.infrastructure.web.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/discovery/artists")
@Tag(name = "Explora", description = "Buscar y conocer artistas emergentes")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
public class DiscoveryController {

    private final SearchDiscoveryArtistsUseCase searchArtists;
    private final GetArtistDiscoveryDetailUseCase getArtistDetail;
    private final DiscoveryWebMapper mapper;

    @GetMapping
    @Operation(summary = "Buscar artistas")
    @ApiResponse(responseCode = "200", description = "Los artistas que cumplen todos los filtros")
    @ApiResponse(responseCode = "400", description = "Algún filtro no es válido")
    public PageResponse<DiscoveryArtistSummaryResponse> search(
            @Parameter(description = "Parte del nombre o de una etiqueta de estilo") @RequestParam(required = false) String name,
            @RequestParam(required = false) Set<String> sizeTiers,
            @Parameter(description = "Ciudad del artista") @RequestParam(required = false) String city,
            @Parameter(description = "País del artista, según MusicBrainz") @RequestParam(required = false) String country,
            @Parameter(example = "INDIE") @RequestParam(required = false) Set<String> genres,
            @RequestParam(required = false) Set<String> excludeGenres,
            @Parameter(description = "Según cuándo toca") @RequestParam(required = false) String liveFilter,
            @Parameter(description = "La ciudad del fan, para `IN_MY_CITY` y `onlyWithDemandInMyCity`")
            @RequestParam(required = false) String myCity,
            @RequestParam(defaultValue = "false") boolean onlyWithReviews,
            @RequestParam(defaultValue = "false") boolean onlyWithDemandInMyCity,
            @Parameter(description = "Dados de alta en los últimos 30 días") @RequestParam(defaultValue = "false") boolean onlyNewOnPlatform,
            @RequestParam(defaultValue = "false") boolean onlyWithMusicBrainz,
            @RequestParam(defaultValue = "GRESK_SCORE") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        DiscoveryFilters filters = new DiscoveryFilters(name, sizeTiers(sizeTiers), city, country, genres(genres), genres(excludeGenres),
                liveFilter == null ? null : LiveFilter.valueOf(liveFilter), myCity, onlyWithReviews, onlyWithDemandInMyCity,
                onlyNewOnPlatform, onlyWithMusicBrainz, DiscoverySortOption.valueOf(sort), PageQuery.of(page, size));
        return PageResponse.of(searchArtists.execute(filters).map(mapper::toResponse));
    }

    @GetMapping("/{artistId}")
    @Operation(summary = "La ficha de un artista", description = "Lo que se sabe de él en GresK, sus valoraciones y sus conciertos.")
    @ApiResponse(responseCode = "200", description = "La ficha")
    @ApiResponse(responseCode = "404", description = "No existe el artista")
    public ArtistDiscoveryDetailResponse getDetail(@PathVariable UUID artistId) {
        return mapper.toResponse(getArtistDetail.execute(ArtistId.of(artistId)));
    }

    private static Set<SizeTier> sizeTiers(Set<String> names) {
        return names == null ? Set.of() : names.stream().map(SizeTier::valueOf).collect(Collectors.toSet());
    }

    private static Set<MusicGenre> genres(Set<String> names) {
        return names == null ? Set.of() : names.stream().map(MusicGenre::valueOf).collect(Collectors.toSet());
    }
}
