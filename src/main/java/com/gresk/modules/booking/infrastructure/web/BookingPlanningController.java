package com.gresk.modules.booking.infrastructure.web;

import com.gresk.modules.booking.application.command.CompleteMilestoneCommand;
import com.gresk.modules.booking.application.command.SkipMilestoneCommand;
import com.gresk.modules.booking.application.command.UpdateDaySheetCommand;
import com.gresk.modules.booking.application.port.in.CompleteMilestoneUseCase;
import com.gresk.modules.booking.application.port.in.GetBookingUseCase;
import com.gresk.modules.booking.application.port.in.SkipMilestoneUseCase;
import com.gresk.modules.booking.application.port.in.UpdateDaySheetUseCase;
import com.gresk.modules.booking.domain.exception.DaySheetNotFoundException;
import com.gresk.modules.booking.domain.model.valueobject.DaySheet;
import com.gresk.modules.booking.infrastructure.web.dto.BookingResponse;
import com.gresk.modules.booking.infrastructure.web.dto.DaySheetResponse;
import com.gresk.modules.booking.infrastructure.web.dto.NotesRequest;
import com.gresk.modules.booking.infrastructure.web.dto.ReasonRequest;
import com.gresk.modules.booking.infrastructure.web.dto.UpdateDaySheetRequest;
import com.gresk.modules.booking.infrastructure.web.mapper.BookingWebMapper;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/bookings/{bookingId}")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Reservas de fecha")
@RequiredArgsConstructor
public class BookingPlanningController {

    private final CompleteMilestoneUseCase completeMilestone;
    private final SkipMilestoneUseCase skipMilestone;
    private final GetBookingUseCase getBooking;
    private final UpdateDaySheetUseCase updateDaySheet;
    private final BookingWebMapper mapper;
    private final SecurityContextService security;

    @PatchMapping("/milestones/{milestoneId}/complete")
    @Operation(summary = "Completar un hito")
    @ApiResponse(responseCode = "200", description = "La reserva actualizada")
    @ApiResponse(responseCode = "400", description = "Las notas son demasiado largas")
    @ApiResponse(responseCode = "404", description = "No existe la reserva o el hito, o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "Ya estaba completado")
    public BookingResponse complete(@PathVariable UUID bookingId, @PathVariable UUID milestoneId,
                                    @Valid @RequestBody(required = false) NotesRequest request) {
        return mapper.toResponse(completeMilestone.execute(new CompleteMilestoneCommand(bookingId, milestoneId, security.currentUserId(),
                request == null ? null : request.notes())));
    }

    @PatchMapping("/milestones/{milestoneId}/skip")
    @Operation(summary = "Omitir un hito")
    @ApiResponse(responseCode = "200", description = "La reserva actualizada")
    @ApiResponse(responseCode = "400", description = "El motivo es demasiado largo")
    @ApiResponse(responseCode = "404", description = "No existe la reserva o el hito, o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "Ya estaba completado")
    public BookingResponse skip(@PathVariable UUID bookingId, @PathVariable UUID milestoneId,
                                @Valid @RequestBody(required = false) ReasonRequest request) {
        return mapper.toResponse(skipMilestone.execute(new SkipMilestoneCommand(bookingId, milestoneId, security.currentUserId(),
                request == null ? null : request.reason())));
    }

    @GetMapping("/day-sheet")
    @Operation(summary = "La hoja de ruta del día")
    @ApiResponse(responseCode = "200", description = "La hoja de ruta")
    @ApiResponse(responseCode = "404", description = "No existe la reserva, es de otra promotora o aún no tiene hoja de ruta")
    public DaySheetResponse daySheet(@PathVariable UUID bookingId) {
        DaySheet daySheet = getBooking.execute(bookingId, security.currentUserId()).booking().getDaySheet();
        if (daySheet == null) throw new DaySheetNotFoundException(bookingId);
        return mapper.toResponse(daySheet);
    }

    @PutMapping("/day-sheet")
    @Operation(summary = "Guardar la hoja de ruta", description = "Sustituye a la anterior.")
    @ApiResponse(responseCode = "200", description = "La reserva, con la hoja de ruta nueva")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "Está cancelada o caducada")
    public BookingResponse updateDaySheet(@PathVariable UUID bookingId, @Valid @RequestBody UpdateDaySheetRequest request) {
        return mapper.toResponse(updateDaySheet.execute(new UpdateDaySheetCommand(bookingId, security.currentUserId(), request.toDaySheet())));
    }
}
