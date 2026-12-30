package com.gresk.modules.show.infrastructure.web;

import com.gresk.modules.show.application.command.CancelShowCommand;
import com.gresk.modules.show.application.command.PlaceHoldCommand;
import com.gresk.modules.show.application.port.in.CancelShowUseCase;
import com.gresk.modules.show.application.port.in.ConfirmShowUseCase;
import com.gresk.modules.show.application.port.in.FinishShowUseCase;
import com.gresk.modules.show.application.port.in.OpenSalesUseCase;
import com.gresk.modules.show.application.port.in.PlaceHoldUseCase;
import com.gresk.modules.show.application.port.in.SettleShowUseCase;
import com.gresk.modules.show.application.port.in.StartExecutionUseCase;
import com.gresk.modules.show.infrastructure.web.dto.CancelShowRequest;
import com.gresk.modules.show.infrastructure.web.dto.PlaceHoldRequest;
import com.gresk.modules.show.infrastructure.web.dto.SettleShowRequest;
import com.gresk.modules.show.infrastructure.web.dto.ShowResponse;
import com.gresk.modules.show.infrastructure.web.mapper.ShowWebMapper;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/shows/{showId}")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Producciones")
@RequiredArgsConstructor
public class ShowStatusController {

    private final PlaceHoldUseCase placeHold;
    private final ConfirmShowUseCase confirmShow;
    private final OpenSalesUseCase openSales;
    private final StartExecutionUseCase startExecution;
    private final FinishShowUseCase finishShow;
    private final SettleShowUseCase settleShow;
    private final CancelShowUseCase cancelShow;
    private final ShowWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping("/hold")
    @Operation(summary = "Poner en opción", description = "Al caducar vuelve a borrador y pierde el recinto.")
    @ApiResponse(responseCode = "200", description = "La producción, en `OPCION_HOLD`")
    @ApiResponse(responseCode = "400", description = "Duración no válida")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "Falta el recinto o no está en borrador")
    public ShowResponse placeHold(@PathVariable UUID showId, @Valid @RequestBody PlaceHoldRequest request) {
        var command = new PlaceHoldCommand(showId, security.currentUserId(), Duration.ofHours(request.holdDurationHours()));
        return mapper.toResponse(placeHold.execute(command));
    }

    @PostMapping("/confirm")
    @Operation(summary = "Confirmar", description = "Necesita fecha y un recinto que el equipo de Gresk haya verificado.")
    @ApiResponse(responseCode = "200", description = "La producción, en `CONFIRMADO`")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "La opción ha caducado")
    @ApiResponse(responseCode = "422", description = "Falta algún dato o no se puede confirmar desde su estado")
    public ShowResponse confirm(@PathVariable UUID showId) {
        return mapper.toResponse(confirmShow.execute(showId, security.currentUserId()));
    }

    @PostMapping("/open-sales")
    @Operation(summary = "Abrir la venta", description = "Publica el evento de la ficha de venta.")
    @ApiResponse(responseCode = "200", description = "La producción, en `EN_VENTA`")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "Falta la simulación o la ficha de venta, o no está confirmada")
    public ShowResponse openSales(@PathVariable UUID showId) {
        return mapper.toResponse(openSales.execute(showId, security.currentUserId()));
    }

    @PostMapping("/start-execution")
    @Operation(summary = "Empezar el día del concierto")
    @ApiResponse(responseCode = "200", description = "La producción, en `EN_EJECUCION`")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "No está en venta")
    public ShowResponse startExecution(@PathVariable UUID showId) {
        return mapper.toResponse(startExecution.execute(showId, security.currentUserId()));
    }

    @PostMapping("/finish")
    @Operation(summary = "Dar el concierto por terminado")
    @ApiResponse(responseCode = "200", description = "La producción, en `FINALIZADO`")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "No está en ejecución")
    public ShowResponse finish(@PathVariable UUID showId) {
        return mapper.toResponse(finishShow.execute(showId, security.currentUserId()));
    }

    @PostMapping("/settle")
    @Operation(summary = "Liquidar", description = "Guarda la asistencia, los ingresos y los costes reales. No se puede deshacer.")
    @ApiResponse(responseCode = "200", description = "La producción, en `LIQUIDADO`")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "Ya está liquidada")
    @ApiResponse(responseCode = "422", description = "No ha terminado")
    public ShowResponse settle(@PathVariable UUID showId, @Valid @RequestBody SettleShowRequest request) {
        return mapper.toResponse(settleShow.execute(request.toCommand(showId, security.currentUserId())));
    }

    @PostMapping("/cancel")
    @Operation(summary = "Cancelar", description = "Solo antes de empezar el concierto. Cancela también su evento: "
            + "las entradas vendidas dejan de valer y quedan por devolver.")
    @ApiResponse(responseCode = "200", description = "La producción, en `CANCELADO`")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "Ya ha empezado, ha terminado o está cancelada")
    public ShowResponse cancel(@PathVariable UUID showId, @Valid @RequestBody(required = false) CancelShowRequest request) {
        String reason = request == null ? null : request.reason();
        return mapper.toResponse(cancelShow.execute(new CancelShowCommand(showId, security.currentUserId(), reason)));
    }
}
