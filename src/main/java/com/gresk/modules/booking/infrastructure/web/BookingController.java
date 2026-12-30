package com.gresk.modules.booking.infrastructure.web;

import com.gresk.modules.booking.application.command.CancelBookingCommand;
import com.gresk.modules.booking.application.command.PromoteHoldCommand;
import com.gresk.modules.booking.application.command.RescheduleBookingCommand;
import com.gresk.modules.booking.application.port.in.CancelBookingUseCase;
import com.gresk.modules.booking.application.port.in.CreateHoldUseCase;
import com.gresk.modules.booking.application.port.in.GetBookingUseCase;
import com.gresk.modules.booking.application.port.in.ListBookingsUseCase;
import com.gresk.modules.booking.application.port.in.PromoteHoldUseCase;
import com.gresk.modules.booking.application.port.in.RescheduleBookingUseCase;
import com.gresk.modules.booking.application.query.ListBookingsQuery;
import com.gresk.modules.booking.domain.model.BookingStatus;
import com.gresk.modules.booking.domain.model.valueobject.DateRange;
import com.gresk.modules.booking.infrastructure.web.dto.BookingResponse;
import com.gresk.modules.booking.infrastructure.web.dto.CreateHoldRequest;
import com.gresk.modules.booking.infrastructure.web.dto.PromoteHoldRequest;
import com.gresk.modules.booking.infrastructure.web.dto.ReasonRequest;
import com.gresk.modules.booking.infrastructure.web.dto.RescheduleBookingRequest;
import com.gresk.modules.booking.infrastructure.web.mapper.BookingWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.web.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/bookings")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Reservas de fecha", description = "Opciones y fechas confirmadas de los artistas de la promotora")
@RequiredArgsConstructor
public class BookingController {

    private final CreateHoldUseCase createHold;
    private final GetBookingUseCase getBooking;
    private final ListBookingsUseCase listBookings;
    private final PromoteHoldUseCase promoteHold;
    private final RescheduleBookingUseCase rescheduleBooking;
    private final CancelBookingUseCase cancelBooking;
    private final BookingWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping("/holds")
    @Operation(summary = "Reservar una fecha", description = "Como primera o segunda opción, con caducidad.")
    @ApiResponse(responseCode = "201", description = "La reserva, con su dirección en `Location`")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "El artista no existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "Choca con la exclusividad de otras fechas; sus ids van en `conflictingBookingIds`")
    @ApiResponse(responseCode = "422", description = "La caducidad ya ha pasado o el estado inicial no es una opción")
    public ResponseEntity<BookingResponse> create(@Valid @RequestBody CreateHoldRequest request) {
        BookingResponse created = mapper.toResponse(createHold.execute(request.toCommand(security.currentUserId())));
        return ResponseEntity.created(URI.create("/api/v1/bookings/" + created.id())).body(created);
    }

    @GetMapping
    @Operation(summary = "Mis reservas entre dos fechas", description = "Por fecha del concierto.")
    @ApiResponse(responseCode = "200", description = "Una página de reservas")
    @ApiResponse(responseCode = "400", description = "Fechas, estado o página no válidos")
    public PageResponse<BookingResponse> list(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @Parameter(description = "Solo las que estén en este estado") @RequestParam(required = false) BookingStatus status,
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Hasta 100") @RequestParam(defaultValue = "20") int size) {
        var query = new ListBookingsQuery(security.currentUserId(), new DateRange(from, to), status, PageQuery.of(page, size));
        return PageResponse.of(listBookings.execute(query).map(mapper::toResponse));
    }

    @GetMapping("/{bookingId}")
    @Operation(summary = "Una reserva")
    @ApiResponse(responseCode = "200", description = "La reserva, con sus hitos y su hoja de ruta")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public BookingResponse getById(@PathVariable UUID bookingId) {
        return mapper.toResponse(getBooking.execute(bookingId, security.currentUserId()));
    }

    @PatchMapping("/{bookingId}/promote")
    @Operation(summary = "Pasar a segunda opción o confirmar")
    @ApiResponse(responseCode = "200", description = "La reserva actualizada")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "No se puede desde su estado, o falta una caducidad futura")
    public BookingResponse promote(@PathVariable UUID bookingId, @Valid @RequestBody PromoteHoldRequest request) {
        return mapper.toResponse(promoteHold.execute(
                new PromoteHoldCommand(bookingId, security.currentUserId(), request.targetStatus(), request.newHoldExpiresAt())));
    }

    @PatchMapping("/{bookingId}/reschedule")
    @Operation(summary = "Cambiar de fecha", description = "Mueve también la hoja de ruta y los hitos que no estén completados.")
    @ApiResponse(responseCode = "200", description = "La reserva actualizada")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "Está cancelada o caducada")
    public BookingResponse reschedule(@PathVariable UUID bookingId, @Valid @RequestBody RescheduleBookingRequest request) {
        return mapper.toResponse(rescheduleBooking.execute(
                new RescheduleBookingCommand(bookingId, security.currentUserId(), request.newEventDate(), request.reason())));
    }

    @PostMapping("/{bookingId}/cancel")
    @Operation(summary = "Cancelar", description = "El motivo, si se da, se añade a las notas.")
    @ApiResponse(responseCode = "200", description = "La reserva, en `CANCELLED`")
    @ApiResponse(responseCode = "400", description = "El motivo es demasiado largo")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "Ya estaba cancelada o caducada")
    public BookingResponse cancel(@PathVariable UUID bookingId, @Valid @RequestBody(required = false) ReasonRequest request) {
        return mapper.toResponse(cancelBooking.execute(
                new CancelBookingCommand(bookingId, security.currentUserId(), request == null ? null : request.reason())));
    }
}
