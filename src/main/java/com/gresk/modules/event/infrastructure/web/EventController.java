package com.gresk.modules.event.infrastructure.web;

import com.gresk.modules.event.application.dto.CalendarEventsResponse;
import com.gresk.modules.event.application.dto.CalendarResponseMapper;
import com.gresk.modules.event.application.dto.EventResponse;
import com.gresk.modules.event.application.dto.EventResponseMapper;
import com.gresk.modules.event.application.dto.HeatmapResponse;
import com.gresk.shared.application.dto.PageResponse;
import com.gresk.modules.event.application.query.CalendarEventsQuery;
import com.gresk.modules.event.application.query.GetEventQuery;
import com.gresk.modules.event.application.query.HeatmapQuery;
import com.gresk.modules.event.application.query.ListEventsQuery;
import com.gresk.modules.event.application.usecase.CreateEventCommand;
import com.gresk.modules.event.application.usecase.CreateEventUseCase;
import com.gresk.modules.event.application.usecase.GetCalendarEventsUseCase;
import com.gresk.modules.event.application.usecase.GetEventUseCase;
import com.gresk.modules.event.application.usecase.GetHeatmapUseCase;
import com.gresk.modules.event.application.usecase.GetLastMinuteEventsUseCase;
import com.gresk.modules.event.application.usecase.ListEventsUseCase;
import com.gresk.modules.event.application.usecase.PublishEventUseCase;
import com.gresk.modules.event.application.usecase.UpdateEventCommand;
import com.gresk.modules.event.application.usecase.UpdateEventUseCase;
import com.gresk.modules.event.application.usecase.ManageDiscountUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
public class EventController {

    private final CreateEventUseCase         createUseCase;
    private final UpdateEventUseCase         updateUseCase;
    private final PublishEventUseCase        publishUseCase;
    private final GetEventUseCase            getUseCase;
    private final ListEventsUseCase          listUseCase;
    private final GetLastMinuteEventsUseCase getLastMinuteUseCase;
    private final ManageDiscountUseCase      manageDiscountUseCase;
    private final GetCalendarEventsUseCase   getCalendarEventsUseCase;
    private final GetHeatmapUseCase          getHeatmapUseCase;
    private final EventResponseMapper        mapper;
    private final CalendarResponseMapper     calendarMapper;

    // ── POST /api/v1/events ──────────────────────────────────────────────────
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<EventResponse> create(
            @RequestPart("data") @Valid CreateEventRequest request,
            @RequestPart(value = "coverImage", required = false) MultipartFile coverImage,
            @AuthenticationPrincipal String promoterId) {

        CreateEventCommand command = new CreateEventCommand(
                promoterId,
                request.title(),
                request.genres(),
                request.price(),
                request.currency(),
                request.totalCapacity(),
                request.eventDate(),
                request.revealAt(),
                request.venueId(),
                coverImage,
                request.artistIds(),
                request.flashDealEnabled(),
                request.flashDealHoursThreshold(),
                request.flashDealDiscountPercent(),
                request.description()
        );
        return ResponseEntity.status(201).body(mapper.toResponse(createUseCase.execute(command)));
    }

    // ── PUT /api/v1/events/{id} ──────────────────────────────────────────────
    @PutMapping(path = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<EventResponse> update(
            @PathVariable String id,
            @RequestPart("data") @Valid UpdateEventRequest request,
            @RequestPart(value = "coverImage", required = false) MultipartFile coverImage,
            @AuthenticationPrincipal String promoterId) {

        UpdateEventCommand command = new UpdateEventCommand(
                id, promoterId,
                request.title(), request.description(), request.genres(),
                request.price(), request.currency(), request.totalCapacity(), request.eventDate(),
                request.venueId(),
                coverImage, request.artistIds()
        );
        return ResponseEntity.ok(mapper.toResponse(updateUseCase.execute(command)));
    }

    // ── PUT /api/v1/events/{id}/publish ──────────────────────────────────────
    @PutMapping("/{id}/publish")
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<EventResponse> publish(
            @PathVariable String id,
            @AuthenticationPrincipal String promoterId) {
        return ResponseEntity.ok(mapper.toResponse(publishUseCase.execute(id, promoterId)));
    }

    // ── GET /api/v1/events/{id} ──────────────────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<EventResponse> getById(@PathVariable String id) {
        return ResponseEntity.ok(mapper.toResponse(getUseCase.execute(new GetEventQuery(id))));
    }

    // ── GET /api/v1/events ───────────────────────────────────────────────────
    @GetMapping
    public ResponseEntity<PageResponse<EventResponse>> list(
            @RequestParam(required = false) String     genre,
            @RequestParam(required = false) String     city,
            @RequestParam(required = false) Instant    dateFrom,
            @RequestParam(required = false) Instant    dateTo,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String     artistName,
            @RequestParam(required = false) String     q,
            @RequestParam(defaultValue = "0")  int    page,
            @RequestParam(defaultValue = "20") int    size) {

        ListEventsQuery query = new ListEventsQuery(
                genre, city, dateFrom, dateTo, minPrice, maxPrice, artistName, q, page, size);

        List<EventResponse> content = listUseCase.execute(query)
                .stream().map(mapper::toResponse).toList();
        long total = listUseCase.count(query);

        return ResponseEntity.ok(PageResponse.of(content, total, PageRequest.of(page, size)));
    }

    // ── GET /api/v1/events/last-minute ───────────────────────────────────────
    @GetMapping("/last-minute")
    public ResponseEntity<List<EventResponse>> getLastMinute() {
        List<EventResponse> result = getLastMinuteUseCase.execute()
                .stream()
                .map(mapper::toResponse)
                .toList();
        return ResponseEntity.ok(result);
    }

    // ── PUT /api/v1/events/{id}/discount ─────────────────────────────────────
    @PutMapping("/{id}/discount")
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<EventResponse> setDiscount(
            @PathVariable String id,
            @RequestBody @Valid DiscountRequest request,
            @AuthenticationPrincipal String promoterId) {
        return ResponseEntity.ok(mapper.toResponse(manageDiscountUseCase.set(
                id, promoterId, request.price(), request.startsHoursBefore(), request.durationHours())));
    }

    // ── DELETE /api/v1/events/{id}/discount ──────────────────────────────────
    @DeleteMapping("/{id}/discount")
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<EventResponse> removeDiscount(
            @PathVariable String id,
            @AuthenticationPrincipal String promoterId) {
        return ResponseEntity.ok(mapper.toResponse(manageDiscountUseCase.remove(id, promoterId)));
    }

    // ── GET /api/v1/events/calendar ──────────────────────────────────────────
    @GetMapping("/calendar")
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<CalendarEventsResponse> getCalendar(
            @AuthenticationPrincipal String promoterId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {

        Instant fromInstant = from.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant toInstant   = to.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();

        CalendarEventsQuery query = new CalendarEventsQuery(promoterId, fromInstant, toInstant);
        return ResponseEntity.ok(calendarMapper.toCalendarResponse(getCalendarEventsUseCase.execute(query)));
    }

    // ── GET /api/v1/events/calendar/heatmap ──────────────────────────────────
    @GetMapping("/calendar/heatmap")
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<HeatmapResponse> getHeatmap(
            @AuthenticationPrincipal String promoterId,
            @RequestParam int year,
            @RequestParam int month) {

        HeatmapQuery query = new HeatmapQuery(promoterId, year, month);
        return ResponseEntity.ok(calendarMapper.toHeatmapResponse(year, month, getHeatmapUseCase.execute(query)));
    }
}
