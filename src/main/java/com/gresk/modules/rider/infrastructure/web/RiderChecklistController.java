package com.gresk.modules.rider.infrastructure.web;

import com.gresk.modules.rider.application.port.in.GetEventChecklistUseCase;
import com.gresk.modules.rider.application.port.in.LinkRiderToEventUseCase;
import com.gresk.modules.rider.application.port.in.ToggleChecklistEntryUseCase;
import com.gresk.modules.rider.application.port.in.UpdateChecklistUseCase;
import com.gresk.modules.rider.infrastructure.web.dto.ChecklistResponse;
import com.gresk.modules.rider.infrastructure.web.dto.ConfirmChecklistEntryRequest;
import com.gresk.modules.rider.infrastructure.web.dto.LinkRiderRequest;
import com.gresk.modules.rider.infrastructure.web.dto.UpdateChecklistRequest;
import com.gresk.modules.rider.infrastructure.web.mapper.ChecklistWebMapper;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/events/{eventId}")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Checklist del rider", description = "Lo que hay que confirmar del rider para cada concierto")
@RequiredArgsConstructor
public class RiderChecklistController {

    private final LinkRiderToEventUseCase linkRider;
    private final GetEventChecklistUseCase getChecklist;
    private final UpdateChecklistUseCase updateChecklist;
    private final ToggleChecklistEntryUseCase toggleEntry;
    private final ChecklistWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping("/rider")
    @Operation(summary = "Vincular un rider al concierto", description = "Crea el checklist con todo lo que pide el rider.")
    @ApiResponse(responseCode = "201", description = "El checklist, con su dirección en `Location`")
    @ApiResponse(responseCode = "400", description = "Falta el rider")
    @ApiResponse(responseCode = "404", description = "El evento o el rider no existen, o son de otra promotora")
    @ApiResponse(responseCode = "409", description = "El concierto ya tiene checklist")
    @ApiResponse(responseCode = "422", description = "El rider es un borrador o está archivado")
    public ResponseEntity<ChecklistResponse> link(@PathVariable UUID eventId, @Valid @RequestBody LinkRiderRequest request) {
        ChecklistResponse created = mapper.toResponse(linkRider.execute(eventId, request.riderId(), security.currentUserId()));
        return ResponseEntity.created(URI.create("/api/v1/events/" + eventId + "/checklist")).body(created);
    }

    @GetMapping("/checklist")
    @Operation(summary = "Ver el checklist", description = "Con lo que haya cambiado en el rider desde que se generó o se puso al día.")
    @ApiResponse(responseCode = "200", description = "El checklist")
    @ApiResponse(responseCode = "404", description = "El evento no existe, es de otra promotora o no tiene checklist")
    public ChecklistResponse get(@PathVariable UUID eventId) {
        return mapper.toResponse(getChecklist.execute(eventId, security.currentUserId()));
    }

    @PutMapping("/checklist")
    @Operation(summary = "Ponerlo al día o cambiar de rider", description = "Conserva lo confirmado que no ha cambiado.")
    @ApiResponse(responseCode = "200", description = "El checklist actualizado")
    @ApiResponse(responseCode = "404", description = "El evento, su checklist o el rider no existen, o son de otra promotora")
    @ApiResponse(responseCode = "422", description = "El rider nuevo es un borrador o está archivado")
    public ChecklistResponse update(@PathVariable UUID eventId, @Valid @RequestBody(required = false) UpdateChecklistRequest request) {
        return mapper.toResponse(updateChecklist.execute(eventId, request == null ? null : request.riderId(), security.currentUserId()));
    }

    @PatchMapping("/checklist/{entryId}/confirm")
    @Operation(summary = "Confirmar un punto", description = "Si ya estaba confirmado, vuelve a quedar pendiente.")
    @ApiResponse(responseCode = "200", description = "El checklist actualizado")
    @ApiResponse(responseCode = "400", description = "Las notas son demasiado largas")
    @ApiResponse(responseCode = "404", description = "El evento, su checklist o el punto no existen, o el evento es de otra promotora")
    public ChecklistResponse toggle(@PathVariable UUID eventId, @PathVariable UUID entryId,
                                    @Valid @RequestBody(required = false) ConfirmChecklistEntryRequest request) {
        return mapper.toResponse(toggleEntry.execute(eventId, entryId, security.currentUserId(),
                request == null ? null : request.confirmedNotes()));
    }
}
