package com.gresk.modules.booking.infrastructure.web;

import com.gresk.modules.booking.application.port.in.CheckExclusivityUseCase;
import com.gresk.modules.booking.application.port.in.GetArtistTimelineUseCase;
import com.gresk.modules.booking.application.port.in.GetVenueGanttUseCase;
import com.gresk.modules.booking.application.query.ArtistTimelineQuery;
import com.gresk.modules.booking.application.query.VenueGanttQuery;
import com.gresk.modules.booking.domain.model.valueobject.DateRange;
import com.gresk.modules.booking.infrastructure.web.dto.CheckExclusivityRequest;
import com.gresk.modules.booking.infrastructure.web.dto.TerritorialConflictResponse;
import com.gresk.modules.booking.infrastructure.web.dto.TimelineEntryResponse;
import com.gresk.modules.booking.infrastructure.web.dto.VenueGanttRowResponse;
import com.gresk.modules.booking.infrastructure.web.mapper.BookingWebMapper;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/bookings")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Reservas de fecha")
@RequiredArgsConstructor
public class BookingCalendarController {

    private final CheckExclusivityUseCase checkExclusivity;
    private final GetVenueGanttUseCase getVenueGantt;
    private final GetArtistTimelineUseCase getArtistTimeline;
    private final BookingWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping("/exclusivity/check")
    @Operation(summary = "Ver si una fecha choca con otras del artista", description = "No reserva nada.")
    @ApiResponse(responseCode = "200", description = "Las reservas con las que chocaría; vacío si ninguna")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    public List<TerritorialConflictResponse> checkExclusivity(@Valid @RequestBody CheckExclusivityRequest request) {
        return checkExclusivity.execute(request.toQuery(security.currentUserId())).stream().map(mapper::toConflict).toList();
    }

    @GetMapping("/venues/gantt")
    @Operation(summary = "Las fechas reservadas de cada sala", description = "Como mucho cuatro años. No va por páginas.")
    @ApiResponse(responseCode = "200", description = "Una fila por sala")
    @ApiResponse(responseCode = "400", description = "Fechas no válidas")
    public List<VenueGanttRowResponse> venueGantt(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @Parameter(description = "Solo esta sala") @RequestParam(required = false) UUID venueId) {
        var query = new VenueGanttQuery(security.currentUserId(), new DateRange(from, to), venueId);
        return getVenueGantt.execute(query).stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/artists/{artistId}/timeline")
    @Operation(summary = "Las fechas de un artista", description = "Por fecha, como mucho cuatro años. No va por páginas.")
    @ApiResponse(responseCode = "200", description = "Sus reservas con esta promotora; vacío si no hay")
    @ApiResponse(responseCode = "400", description = "Fechas no válidas")
    public List<TimelineEntryResponse> artistTimeline(
            @PathVariable UUID artistId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {
        var query = new ArtistTimelineQuery(security.currentUserId(), artistId, new DateRange(from, to));
        return getArtistTimeline.execute(query).stream().map(mapper::toTimelineEntry).toList();
    }
}
