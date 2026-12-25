package com.gresk.modules.logistics.infrastructure.web;

import com.gresk.modules.logistics.application.port.in.CreateRoomingListUseCase;
import com.gresk.modules.logistics.application.port.in.ExportRoomingListUseCase;
import com.gresk.modules.logistics.application.port.in.GenerateRoomAssignmentsUseCase;
import com.gresk.modules.logistics.application.port.in.GetRoomingListUseCase;
import com.gresk.modules.logistics.application.port.in.ListRoomingListsByTourUseCase;
import com.gresk.modules.logistics.application.port.in.UpdateRoomAssignmentsUseCase;
import com.gresk.modules.logistics.application.port.in.UpdateRoomingListUseCase;
import com.gresk.modules.logistics.infrastructure.web.dto.CreateRoomingListRequest;
import com.gresk.modules.logistics.infrastructure.web.dto.RoomingListResponse;
import com.gresk.modules.logistics.infrastructure.web.dto.UpdateRoomAssignmentsRequest;
import com.gresk.modules.logistics.infrastructure.web.dto.UpdateRoomingListRequest;
import com.gresk.modules.logistics.infrastructure.web.mapper.RoomingListWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.web.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/logistics/rooming-lists")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Logística: habitaciones", description = "Los hoteles de una gira y quién duerme en cada habitación")
@RequiredArgsConstructor
public class RoomingListController {

    private final CreateRoomingListUseCase createRoomingList;
    private final GetRoomingListUseCase getRoomingList;
    private final ListRoomingListsByTourUseCase listRoomingLists;
    private final UpdateRoomingListUseCase updateRoomingList;
    private final GenerateRoomAssignmentsUseCase generateAssignments;
    private final UpdateRoomAssignmentsUseCase updateAssignments;
    private final ExportRoomingListUseCase exportRoomingList;
    private final RoomingListWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping
    @Operation(summary = "Añadir una estancia de hotel a una gira")
    @ApiResponse(responseCode = "201", description = "La estancia, con su dirección en `Location`")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "La gira no existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "La salida no es posterior a la entrada")
    public ResponseEntity<RoomingListResponse> create(@Valid @RequestBody CreateRoomingListRequest request) {
        RoomingListResponse roomingList = mapper.toResponse(
                createRoomingList.execute(request.tourId(), security.currentUserId(), request.stay(), request.toAllotments()));
        return ResponseEntity.created(URI.create("/api/v1/logistics/rooming-lists/" + roomingList.id())).body(roomingList);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Una estancia y su reparto")
    @ApiResponse(responseCode = "200", description = "La estancia")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public RoomingListResponse get(@PathVariable UUID id) {
        return mapper.toResponse(getRoomingList.execute(id, security.currentUserId()));
    }

    @GetMapping("/by-tour/{tourId}")
    @Operation(summary = "Las estancias de una gira", description = "Por fecha de entrada.")
    @ApiResponse(responseCode = "200", description = "Una página de estancias")
    @ApiResponse(responseCode = "400", description = "Página no válida")
    @ApiResponse(responseCode = "404", description = "La gira no existe o es de otra promotora")
    public PageResponse<RoomingListResponse> listByTour(
            @PathVariable UUID tourId, @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Hasta 100") @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listRoomingLists.execute(tourId, security.currentUserId(), PageQuery.of(page, size)).map(mapper::toResponse));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Cambiar el hotel, las noches y las habitaciones contratadas",
            description = "Si cambia cuántas habitaciones hay de algún tipo, el reparto se vacía.")
    @ApiResponse(responseCode = "200", description = "La estancia actualizada")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "Otra petición la ha cambiado a la vez")
    @ApiResponse(responseCode = "422", description = "La salida no es posterior a la entrada")
    public RoomingListResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateRoomingListRequest request) {
        return mapper.toResponse(updateRoomingList.execute(id, security.currentUserId(), request.stay(), request.toAllotments()));
    }

    @PostMapping("/{id}/generate-assignments")
    @Operation(summary = "Repartir las habitaciones", description = "Según las preferencias de cada persona. Sustituye al reparto que hubiera.")
    @ApiResponse(responseCode = "200", description = "La estancia con su reparto")
    @ApiResponse(responseCode = "404", description = "No existe, es de otra promotora o la gira no tiene grupo de viaje")
    @ApiResponse(responseCode = "409", description = "Otra petición la ha cambiado a la vez")
    @ApiResponse(responseCode = "422", description = "No hay habitaciones para todos")
    public RoomingListResponse generateAssignments(@PathVariable UUID id) {
        return mapper.toResponse(generateAssignments.execute(id, security.currentUserId()));
    }

    @PutMapping("/{id}/assignments")
    @Operation(summary = "Repartir las habitaciones a mano", description = "Sustituye todo el reparto.")
    @ApiResponse(responseCode = "200", description = "La estancia con su reparto")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "Otra petición la ha cambiado a la vez, o un `id` es de otra estancia")
    @ApiResponse(responseCode = "422", description = "Usa más habitaciones de las contratadas, alguien no cabe o está en dos")
    public RoomingListResponse updateAssignments(@PathVariable UUID id, @Valid @RequestBody UpdateRoomAssignmentsRequest request) {
        return mapper.toResponse(updateAssignments.execute(id, security.currentUserId(), request.toAssignments()));
    }

    @GetMapping(value = "/{id}/export.csv", produces = "text/csv")
    @Operation(summary = "El reparto en CSV, para el hotel", description = "Una fila por habitación, con los nombres de quienes duermen en ella.")
    @ApiResponse(responseCode = "200", description = "El CSV, para descargar")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public ResponseEntity<byte[]> exportCsv(@PathVariable UUID id) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"rooming-list-" + id + ".csv\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(mapper.toCsv(exportRoomingList.execute(id, security.currentUserId())).getBytes(StandardCharsets.UTF_8));
    }
}
