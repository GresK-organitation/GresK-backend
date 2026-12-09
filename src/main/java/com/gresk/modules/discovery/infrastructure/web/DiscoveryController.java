package com.gresk.modules.discovery.infrastructure.web;

import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.discovery.application.usecase.GetArtistDiscoveryDetailUseCase;
import com.gresk.modules.discovery.application.usecase.SearchDiscoveryArtistsUseCase;
import com.gresk.modules.discovery.domain.port.out.DiscoveryFilters;
import com.gresk.shared.application.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;

@RestController
@RequestMapping("/api/v1/discovery")
@RequiredArgsConstructor
@Tag(name = "Discovery", description = "Descubrimiento de artistas emergentes con comunidad real en GresK")
public class DiscoveryController {

    private final SearchDiscoveryArtistsUseCase searchDiscoveryArtistsUseCase;
    private final GetArtistDiscoveryDetailUseCase getArtistDiscoveryDetailUseCase;
    private final DiscoveryFilterQueryMapper filterQueryMapper;
    private final DiscoveryResponseMapper responseMapper;

    @GetMapping("/artists")
    @Operation(summary = "Busca artistas emergentes por nombre y con filtros de tamaño, ubicación, actividad en vivo, género y comunidad")
    public ResponseEntity<PageResponse<DiscoveryArtistSummaryResponse>> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Set<String> sizeTiers,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) Set<String> genres,
            @RequestParam(required = false) Set<String> excludeGenres,
            @RequestParam(required = false) String liveFilter,
            @RequestParam(required = false) String myCity,
            @RequestParam(defaultValue = "false") boolean onlyWithReviews,
            @RequestParam(defaultValue = "false") boolean onlyWithDemandInMyCity,
            @RequestParam(defaultValue = "false") boolean onlyNewOnPlatform,
            @RequestParam(defaultValue = "false") boolean onlyWithMusicBrainz,
            @RequestParam(required = false) String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        DiscoveryFilters filters = filterQueryMapper.toFilters(name, sizeTiers, city, country, genres, excludeGenres,
                liveFilter, myCity, onlyWithReviews, onlyWithDemandInMyCity, onlyNewOnPlatform, onlyWithMusicBrainz,
                sort, page, size);

        var result = searchDiscoveryArtistsUseCase.execute(filters);
        return ResponseEntity.ok(toResponse(result));
    }

    @GetMapping("/artists/{artistId}")
    @Operation(summary = "Ficha completa de un artista emergente")
    public ResponseEntity<ArtistDiscoveryDetailResponse> getDetail(@PathVariable String artistId) {
        var detail = getArtistDiscoveryDetailUseCase.execute(ArtistId.of(artistId));
        return ResponseEntity.ok(responseMapper.toResponse(detail));
    }

    private PageResponse<DiscoveryArtistSummaryResponse> toResponse(
            PageResponse<com.gresk.modules.discovery.domain.port.out.DiscoveryArtistSummary> page) {
        return new PageResponse<>(
                page.content().stream().map(responseMapper::toResponse).toList(),
                page.totalElements(), page.page(), page.size(), page.totalPages()
        );
    }
}
