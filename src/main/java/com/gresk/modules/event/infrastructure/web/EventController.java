package com.gresk.modules.event.infrastructure.web;

import com.gresk.modules.event.application.port.in.ChangeTicketVatRateUseCase;
import com.gresk.modules.event.application.port.in.CreateEventUseCase;
import com.gresk.modules.event.application.port.in.GetCalendarEventsUseCase;
import com.gresk.modules.event.application.port.in.GetEventUseCase;
import com.gresk.modules.event.application.port.in.GetHeatmapUseCase;
import com.gresk.modules.event.application.port.in.GetLastMinuteEventsUseCase;
import com.gresk.modules.event.application.port.in.ListEventsUseCase;
import com.gresk.modules.event.application.port.in.PublishEventUseCase;
import com.gresk.modules.event.application.port.in.RemoveDiscountUseCase;
import com.gresk.modules.event.application.port.in.SetDiscountUseCase;
import com.gresk.modules.event.application.port.in.UpdateEventUseCase;
import com.gresk.modules.event.application.query.CalendarEventsQuery;
import com.gresk.modules.event.application.query.GetEventQuery;
import com.gresk.modules.event.application.query.HeatmapQuery;
import com.gresk.modules.event.application.query.ListEventsQuery;
import com.gresk.modules.event.infrastructure.web.dto.CalendarEventsResponse;
import com.gresk.modules.event.infrastructure.web.dto.CreateEventRequest;
import com.gresk.modules.event.infrastructure.web.dto.DiscountRequest;
import com.gresk.modules.event.infrastructure.web.dto.EventResponse;
import com.gresk.modules.event.infrastructure.web.dto.HeatmapResponse;
import com.gresk.modules.event.infrastructure.web.dto.TicketVatRateRequest;
import com.gresk.modules.event.infrastructure.web.dto.UpdateEventRequest;
import com.gresk.modules.event.infrastructure.web.mapper.CalendarWebMapper;
import com.gresk.modules.event.infrastructure.web.mapper.EventWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.web.FileUploads;
import com.gresk.shared.infrastructure.web.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/events")
@Tag(name = "Eventos", description = "Fichas de conciertos, buscador público y calendario de la promotora")
@RequiredArgsConstructor
public class EventController {

    private static final String NOT_MINE = "No existe o no es mío";

    private final CreateEventUseCase createEvent;
    private final UpdateEventUseCase updateEvent;
    private final PublishEventUseCase publishEvent;
    private final GetEventUseCase getEvent;
    private final ListEventsUseCase listEvents;
    private final GetLastMinuteEventsUseCase getLastMinuteEvents;
    private final SetDiscountUseCase setDiscount;
    private final RemoveDiscountUseCase removeDiscount;
    private final ChangeTicketVatRateUseCase changeTicketVatRate;
    private final GetCalendarEventsUseCase getCalendarEvents;
    private final GetHeatmapUseCase getHeatmap;
    private final EventWebMapper mapper;
    private final CalendarWebMapper calendarMapper;
    private final SecurityContextService security;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('PROMOTER')")
    @Operation(summary = "Crear un evento", description = "Se crea en borrador. Si la portada no se puede subir, se crea sin ella.")
    @ApiResponse(responseCode = "201", description = "Creado; `Location` apunta a su ficha")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "403", description = "La cuenta de promotora aún no está aprobada")
    @ApiResponse(responseCode = "404", description = "No existe la sala")
    public ResponseEntity<EventResponse> create(@RequestPart("data") @Valid CreateEventRequest request,
                                                @RequestPart(value = "coverImage", required = false) MultipartFile coverImage) {
        EventResponse created = mapper.toResponse(createEvent.execute(
                request.toCommand(security.currentUserId(), FileUploads.coverImage(coverImage))));
        return ResponseEntity.created(URI.create("/api/v1/events/" + created.id())).body(created);
    }

    @PutMapping(path = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('PROMOTER')")
    @Operation(summary = "Editar mi evento", description = "Solo cambia los campos que se envían. También con la venta abierta.")
    @ApiResponse(responseCode = "200", description = "La ficha actualizada")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = NOT_MINE)
    @ApiResponse(responseCode = "422", description = "Terminado, cancelado, o un aforo menor que las entradas vendidas")
    public EventResponse update(@PathVariable UUID id, @RequestPart("data") @Valid UpdateEventRequest request,
                                @RequestPart(value = "coverImage", required = false) MultipartFile coverImage) {
        return mapper.toResponse(updateEvent.execute(
                request.toCommand(id, security.currentUserId(), FileUploads.coverImage(coverImage))));
    }

    @PutMapping("/{id}/publish")
    @PreAuthorize("hasRole('PROMOTER')")
    @Operation(summary = "Abrir la venta de mi evento")
    @ApiResponse(responseCode = "200", description = "A la venta")
    @ApiResponse(responseCode = "404", description = NOT_MINE)
    @ApiResponse(responseCode = "422", description = "No es un borrador, o le falta género, precio, aforo o fecha")
    public EventResponse publish(@PathVariable UUID id) {
        return mapper.toResponse(publishEvent.execute(id, security.currentUserId()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ficha de un evento", description = "Pública. Un borrador solo lo ve su promotora.")
    @ApiResponse(responseCode = "200", description = "La ficha")
    @ApiResponse(responseCode = "404", description = "No existe o aún es un borrador")
    public EventResponse getById(@PathVariable UUID id) {
        return mapper.toResponse(getEvent.execute(new GetEventQuery(id, security.findCurrentUserId().orElse(null))));
    }

    @GetMapping
    @Operation(summary = "Buscar eventos publicados", description = "Público, por fecha. Todos los filtros son opcionales y se suman.")
    @ApiResponse(responseCode = "200", description = "Una página de eventos")
    @ApiResponse(responseCode = "400", description = "Género, fecha o página no válidos")
    public PageResponse<EventResponse> list(
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Instant dateFrom,
            @RequestParam(required = false) Instant dateTo,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String artistName,
            @Parameter(description = "Título, artista, sala o ciudad") @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        ListEventsQuery query = new ListEventsQuery(genre, city, dateFrom, dateTo, minPrice, maxPrice, artistName, q,
                PageQuery.of(page, size));
        return PageResponse.of(listEvents.execute(query).map(mapper::toResponse));
    }

    @GetMapping("/last-minute")
    @Operation(summary = "Última hora", description = "Público. Empiezan en las próximas 48 horas y les quedan plazas.")
    @ApiResponse(responseCode = "200", description = "Una página de eventos, por hora de inicio")
    public PageResponse<EventResponse> lastMinute(@RequestParam(defaultValue = "0") int page,
                                                  @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(getLastMinuteEvents.execute(PageQuery.of(page, size)).map(mapper::toResponse));
    }

    @PutMapping("/{id}/discount")
    @PreAuthorize("hasRole('PROMOTER')")
    @Operation(summary = "Rebajar la entrada", description = "Sustituye a la rebaja anterior. Se puede hasta que empieza el evento.")
    @ApiResponse(responseCode = "200", description = "El evento con la rebaja, activa o preparada")
    @ApiResponse(responseCode = "400", description = "El precio no es menor que el original")
    @ApiResponse(responseCode = "404", description = NOT_MINE)
    @ApiResponse(responseCode = "422", description = "Ya ha empezado, ha terminado o no tiene precio")
    public EventResponse setDiscount(@PathVariable UUID id, @RequestBody @Valid DiscountRequest request) {
        return mapper.toResponse(setDiscount.execute(request.toCommand(id, security.currentUserId())));
    }

    @DeleteMapping("/{id}/discount")
    @PreAuthorize("hasRole('PROMOTER')")
    @Operation(summary = "Quitar la rebaja", description = "Devuelve el evento con su precio original.")
    @ApiResponse(responseCode = "200", description = "El evento sin rebaja")
    @ApiResponse(responseCode = "404", description = NOT_MINE)
    public EventResponse removeDiscount(@PathVariable UUID id) {
        return mapper.toResponse(removeDiscount.execute(id, security.currentUserId()));
    }

    @PutMapping("/{id}/ticket-vat")
    @PreAuthorize("hasRole('PROMOTER')")
    @Operation(summary = "Cambiar el IVA de la entrada",
            description = "El que lleva dentro el precio: 10 % mientras no se cambie. No altera lo que se cobra, solo las cuentas sin IVA.")
    @ApiResponse(responseCode = "200", description = "El evento con su IVA")
    @ApiResponse(responseCode = "400", description = "No está entre 0 y 100")
    @ApiResponse(responseCode = "404", description = NOT_MINE)
    public EventResponse changeTicketVatRate(@PathVariable UUID id, @RequestBody @Valid TicketVatRateRequest request) {
        return mapper.toResponse(changeTicketVatRate.execute(id, security.currentUserId(), request.rate()));
    }

    @GetMapping("/calendar")
    @PreAuthorize("hasRole('PROMOTER')")
    @Operation(summary = "Mis eventos entre dos días", description = "Los dos incluidos, en cualquier estado.")
    @ApiResponse(responseCode = "200", description = "Los eventos, por fecha")
    public CalendarEventsResponse calendar(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                           @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        CalendarEventsQuery query = new CalendarEventsQuery(security.currentUserId(),
                from.atStartOfDay(ZoneOffset.UTC).toInstant(), to.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant());
        return calendarMapper.toCalendarResponse(getCalendarEvents.execute(query));
    }

    @GetMapping("/calendar/heatmap")
    @PreAuthorize("hasRole('PROMOTER')")
    @Operation(summary = "Ocupación de mis eventos cada día de un mes")
    @ApiResponse(responseCode = "200", description = "Un elemento por día del mes")
    @ApiResponse(responseCode = "400", description = "Mes no válido")
    public HeatmapResponse heatmap(@RequestParam int year, @RequestParam @Min(1) @Max(12) int month) {
        YearMonth yearMonth = YearMonth.of(year, month);
        return calendarMapper.toHeatmapResponse(yearMonth, getHeatmap.execute(new HeatmapQuery(security.currentUserId(), yearMonth)));
    }
}
