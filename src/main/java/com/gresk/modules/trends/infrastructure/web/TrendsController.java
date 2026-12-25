package com.gresk.modules.trends.infrastructure.web;

import com.gresk.modules.trends.application.port.in.GetHighestSellThroughUseCase;
import com.gresk.modules.trends.application.port.in.GetMostDiscussedEventsUseCase;
import com.gresk.modules.trends.application.port.in.GetMostReviewedArtistsUseCase;
import com.gresk.modules.trends.application.port.in.GetMostVisitedVenuesUseCase;
import com.gresk.modules.trends.application.port.in.GetTopRatedArtistsUseCase;
import com.gresk.modules.trends.application.port.in.GetTrendingGenresUseCase;
import com.gresk.modules.trends.application.query.RankingQuery;
import com.gresk.modules.trends.application.query.TopRatedArtistsQuery;
import com.gresk.modules.trends.application.query.TrendingGenresQuery;
import com.gresk.modules.trends.domain.model.Period;
import com.gresk.modules.trends.infrastructure.web.dto.HighestSellThroughResponse;
import com.gresk.modules.trends.infrastructure.web.dto.MostDiscussedEventResponse;
import com.gresk.modules.trends.infrastructure.web.dto.MostReviewedArtistResponse;
import com.gresk.modules.trends.infrastructure.web.dto.MostVisitedVenueResponse;
import com.gresk.modules.trends.infrastructure.web.dto.TopRatedArtistResponse;
import com.gresk.modules.trends.infrastructure.web.dto.TrendingGenreResponse;
import com.gresk.modules.trends.infrastructure.web.mapper.TrendsWebMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/tendencias")
@Tag(name = "Tendencias", description = "Clasificaciones públicas. Se guardan cinco minutos y `limit` va de 1 a 100")
@RequiredArgsConstructor
public class TrendsController {

    private final GetTopRatedArtistsUseCase getTopRatedArtists;
    private final GetMostReviewedArtistsUseCase getMostReviewedArtists;
    private final GetMostVisitedVenuesUseCase getMostVisitedVenues;
    private final GetMostDiscussedEventsUseCase getMostDiscussedEvents;
    private final GetHighestSellThroughUseCase getHighestSellThrough;
    private final GetTrendingGenresUseCase getTrendingGenres;
    private final TrendsWebMapper mapper;

    @GetMapping("/artists/top-rated")
    @Operation(summary = "Artistas mejor valorados", description = "Por la nota media de sus conciertos, contando toda su historia.")
    @ApiResponse(responseCode = "200", description = "Del mejor al peor")
    public List<TopRatedArtistResponse> topRatedArtists(
            @Parameter(description = "Con menos reseñas no entra") @RequestParam(defaultValue = "5") int minReviews,
            @RequestParam(defaultValue = "10") int limit) {
        return getTopRatedArtists.execute(new TopRatedArtistsQuery(minReviews, limit)).stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/artists/most-reviewed")
    @Operation(summary = "Artistas con más reseñas", description = "Una reseña cuenta para todo el cartel de esa noche.")
    @ApiResponse(responseCode = "200", description = "De más a menos")
    @ApiResponse(responseCode = "400", description = "Falta una fecha o el periodo acaba antes de empezar")
    public List<MostReviewedArtistResponse> mostReviewedArtists(
            @Parameter(example = "2026-01-01T00:00:00Z") @RequestParam Instant from,
            @Parameter(description = "No se incluye", example = "2026-02-01T00:00:00Z") @RequestParam Instant to,
            @RequestParam(defaultValue = "10") int limit) {
        return getMostReviewedArtists.execute(new RankingQuery(new Period(from, to), limit)).stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/venues/most-visited")
    @Operation(summary = "Salas más visitadas", description = "Por entradas vendidas para los conciertos del periodo, usadas o no.")
    @ApiResponse(responseCode = "200", description = "De más a menos")
    @ApiResponse(responseCode = "400", description = "Falta una fecha o el periodo acaba antes de empezar")
    public List<MostVisitedVenueResponse> mostVisitedVenues(
            @Parameter(example = "2026-01-01T00:00:00Z") @RequestParam Instant from,
            @Parameter(description = "No se incluye", example = "2026-02-01T00:00:00Z") @RequestParam Instant to,
            @RequestParam(defaultValue = "10") int limit) {
        return getMostVisitedVenues.execute(new RankingQuery(new Period(from, to), limit)).stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/events/most-discussed")
    @Operation(summary = "Conciertos más comentados", description = "Por reseñas escritas en el periodo.")
    @ApiResponse(responseCode = "200", description = "De más a menos")
    @ApiResponse(responseCode = "400", description = "Falta una fecha o el periodo acaba antes de empezar")
    public List<MostDiscussedEventResponse> mostDiscussedEvents(
            @Parameter(example = "2026-01-01T00:00:00Z") @RequestParam Instant from,
            @Parameter(description = "No se incluye", example = "2026-02-01T00:00:00Z") @RequestParam Instant to,
            @RequestParam(defaultValue = "10") int limit) {
        return getMostDiscussedEvents.execute(new RankingQuery(new Period(from, to), limit)).stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/events/highest-sell-through")
    @Operation(summary = "Conciertos que más se llenan", description = "Por la parte del aforo vendida, también los agotados.")
    @ApiResponse(responseCode = "200", description = "De más a menos")
    @ApiResponse(responseCode = "400", description = "Falta una fecha o el periodo acaba antes de empezar")
    public List<HighestSellThroughResponse> highestSellThrough(
            @Parameter(example = "2026-01-01T00:00:00Z") @RequestParam Instant from,
            @Parameter(description = "No se incluye", example = "2026-02-01T00:00:00Z") @RequestParam Instant to,
            @RequestParam(defaultValue = "10") int limit) {
        return getHighestSellThrough.execute(new RankingQuery(new Period(from, to), limit)).stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/genres/trending")
    @Operation(summary = "Géneros en tendencia", description = "Cuánto crece la oferta de conciertos de cada género entre dos periodos.")
    @ApiResponse(responseCode = "200", description = "Los que más crecen primero")
    @ApiResponse(responseCode = "400", description = "Falta una fecha o un periodo acaba antes de empezar")
    public List<TrendingGenreResponse> trendingGenres(
            @RequestParam Instant currentFrom, @RequestParam Instant currentTo,
            @Parameter(description = "Con qué se compara") @RequestParam Instant previousFrom, @RequestParam Instant previousTo,
            @RequestParam(defaultValue = "10") int limit) {
        return getTrendingGenres.execute(new TrendingGenresQuery(new Period(currentFrom, currentTo), new Period(previousFrom, previousTo), limit))
                .stream().map(mapper::toResponse).toList();
    }
}
