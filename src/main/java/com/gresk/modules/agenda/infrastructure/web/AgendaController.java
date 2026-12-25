package com.gresk.modules.agenda.infrastructure.web;

import com.gresk.modules.agenda.application.command.DeleteAgendaEntryCommand;
import com.gresk.modules.agenda.application.command.UpdateAgendaEntryCommand;
import com.gresk.modules.agenda.application.dto.AgendaItemType;
import com.gresk.modules.agenda.application.port.in.CompleteTaskUseCase;
import com.gresk.modules.agenda.application.port.in.CreateAgendaEntryUseCase;
import com.gresk.modules.agenda.application.port.in.DeleteAgendaEntryUseCase;
import com.gresk.modules.agenda.application.port.in.GetAgendaEntryUseCase;
import com.gresk.modules.agenda.application.port.in.GetAgendaViewUseCase;
import com.gresk.modules.agenda.application.port.in.UpdateAgendaEntryUseCase;
import com.gresk.modules.agenda.application.query.AgendaViewQuery;
import com.gresk.modules.agenda.domain.model.valueobject.AgendaPeriod;
import com.gresk.modules.agenda.domain.model.valueobject.UpdateScope;
import com.gresk.modules.agenda.infrastructure.web.dto.AgendaEntryRequest;
import com.gresk.modules.agenda.infrastructure.web.dto.AgendaEntryResponse;
import com.gresk.modules.agenda.infrastructure.web.dto.AgendaViewResponse;
import com.gresk.modules.agenda.infrastructure.web.dto.CreateAgendaEntryRequest;
import com.gresk.modules.agenda.infrastructure.web.mapper.AgendaWebMapper;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/agenda")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Agenda", description = "Tareas, citas y recordatorios de la promotora")
@RequiredArgsConstructor
public class AgendaController {

    private final CreateAgendaEntryUseCase createEntry;
    private final GetAgendaEntryUseCase getEntry;
    private final UpdateAgendaEntryUseCase updateEntry;
    private final DeleteAgendaEntryUseCase deleteEntry;
    private final CompleteTaskUseCase completeTask;
    private final GetAgendaViewUseCase getView;
    private final AgendaWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping("/entries")
    @Operation(summary = "Añadir una tarea, una cita o un recordatorio", description = "Puede repetirse cada día, semana o mes.")
    @ApiResponse(responseCode = "201", description = "La entrada, con su dirección en `Location`")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "422", description = "Le falta el principio, o termina antes de empezar")
    public ResponseEntity<AgendaEntryResponse> create(@Valid @RequestBody CreateAgendaEntryRequest request) {
        AgendaEntryResponse created = mapper.toResponse(createEntry.execute(request.toCommand(security.currentUserId())));
        return ResponseEntity.created(URI.create("/api/v1/agenda/entries/" + created.id())).body(created);
    }

    @GetMapping("/entries/{id}")
    @Operation(summary = "Una entrada")
    @ApiResponse(responseCode = "200", description = "La entrada")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public AgendaEntryResponse getById(@PathVariable UUID id) {
        return mapper.toResponse(getEntry.execute(id, security.currentUserId()));
    }

    @PutMapping("/entries/{id}")
    @Operation(summary = "Cambiar una entrada", description = "En una serie, `scope` dice si cambian todas, solo una o una y las siguientes.")
    @ApiResponse(responseCode = "200", description = "La entrada con los datos nuevos; es otra si solo cambia parte de una serie")
    @ApiResponse(responseCode = "400", description = "Datos no válidos, o falta `occurrenceDate`")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "No se repite en esa fecha, le falta el principio o termina antes de empezar")
    public AgendaEntryResponse update(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "ALL") UpdateScope scope,
            @Parameter(description = "La repetición que cambia, tal como la da la agenda") @RequestParam(required = false) Instant occurrenceDate,
            @Valid @RequestBody AgendaEntryRequest request) {
        return mapper.toResponse(updateEntry.execute(
                new UpdateAgendaEntryCommand(id, security.currentUserId(), scope, occurrenceDate, request.toDetails())));
    }

    @DeleteMapping("/entries/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Borrar una entrada", description = "En una serie, `scope` dice si se borran todas, solo una o una y las siguientes.")
    @ApiResponse(responseCode = "204", description = "Borrada")
    @ApiResponse(responseCode = "400", description = "Falta `occurrenceDate`")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "No se repite en esa fecha")
    public void delete(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "ALL") UpdateScope scope,
            @Parameter(description = "La repetición que se borra, tal como la da la agenda") @RequestParam(required = false) Instant occurrenceDate) {
        deleteEntry.execute(new DeleteAgendaEntryCommand(id, security.currentUserId(), scope, occurrenceDate));
    }

    @PatchMapping("/entries/{id}/complete")
    @Operation(summary = "Completar una tarea", description = "Si se repite, las completa todas.")
    @ApiResponse(responseCode = "200", description = "La tarea completada")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "No es una tarea o ya estaba completada")
    public AgendaEntryResponse complete(@PathVariable UUID id) {
        return mapper.toResponse(completeTask.execute(id, security.currentUserId()));
    }

    @GetMapping("/view")
    @Operation(summary = "La agenda entre dos días", description = """
            Junta las entradas, las repeticiones de cada serie y los conciertos de la promotora, por orden de comienzo. Los días son de Madrid \
            y como mucho un año. No va por páginas: se pinta entera en un calendario.""")
    @ApiResponse(responseCode = "200", description = "Las líneas de la agenda")
    @ApiResponse(responseCode = "400", description = "Fechas o tipos no válidos")
    public AgendaViewResponse view(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @Parameter(description = "Incluido") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @Parameter(description = "Sin tipos, todo") @RequestParam(required = false) Set<@NotNull AgendaItemType> types) {
        return mapper.toResponse(getView.execute(new AgendaViewQuery(security.currentUserId(), AgendaPeriod.ofDays(from, to), types)));
    }
}
