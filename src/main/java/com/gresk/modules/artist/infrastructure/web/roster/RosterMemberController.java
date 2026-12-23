package com.gresk.modules.artist.infrastructure.web.roster;

import com.gresk.modules.artist.application.port.in.roster.AddRosterMemberUseCase;
import com.gresk.modules.artist.application.port.in.roster.DeactivateRosterMemberUseCase;
import com.gresk.modules.artist.application.port.in.roster.ListRosterMembersUseCase;
import com.gresk.modules.artist.application.port.in.roster.UpdateRosterMemberUseCase;
import com.gresk.modules.artist.domain.model.roster.RosterMember;
import com.gresk.modules.artist.infrastructure.web.dto.roster.AddRosterMemberRequest;
import com.gresk.modules.artist.infrastructure.web.dto.roster.RosterMemberResponse;
import com.gresk.modules.artist.infrastructure.web.dto.roster.UpdateRosterMemberRequest;
import com.gresk.modules.artist.infrastructure.web.mapper.roster.RosterWebMapper;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@Tag(name = "Equipo de un artista", description = "Agentes, mánagers y demás contactos de un artista")
@RestController
@RequestMapping("/api/v1/artists/{artistId}/roster")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PROMOTER')")
public class RosterMemberController {

    private static final String NOT_MINE = "El artista o la persona no existe o no es mío";

    private final AddRosterMemberUseCase addMember;
    private final ListRosterMembersUseCase listMembers;
    private final UpdateRosterMemberUseCase updateMember;
    private final DeactivateRosterMemberUseCase deactivateMember;
    private final RosterWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping
    @Operation(summary = "Añadir a alguien al equipo")
    @ApiResponse(responseCode = "201", description = "Añadido")
    @ApiResponse(responseCode = "400", description = "Falta algún dato o no es válido")
    @ApiResponse(responseCode = "404", description = NOT_MINE)
    public ResponseEntity<RosterMemberResponse> add(@PathVariable UUID artistId, @RequestBody @Valid AddRosterMemberRequest request) {
        RosterMember member = addMember.execute(request.toCommand(artistId, security.currentUserId()));
        return ResponseEntity.created(URI.create("/api/v1/artists/" + artistId + "/roster/" + member.getId().value()))
                .body(mapper.toResponse(member));
    }

    @GetMapping
    @Operation(summary = "Ver el equipo", description = "También quien está inactivo.")
    @ApiResponse(responseCode = "200", description = "El equipo, vacío si no hay nadie")
    @ApiResponse(responseCode = "404", description = NOT_MINE)
    public List<RosterMemberResponse> list(@PathVariable UUID artistId) {
        return listMembers.execute(artistId, security.currentUserId()).stream().map(mapper::toResponse).toList();
    }

    @PutMapping("/{rosterMemberId}")
    @Operation(summary = "Cambiar los datos de alguien del equipo")
    @ApiResponse(responseCode = "200", description = "Guardado")
    @ApiResponse(responseCode = "400", description = "Falta algún dato o no es válido")
    @ApiResponse(responseCode = "404", description = NOT_MINE)
    @ApiResponse(responseCode = "409", description = "Alguien lo ha cambiado a la vez")
    public RosterMemberResponse update(@PathVariable UUID artistId, @PathVariable UUID rosterMemberId,
                                       @RequestBody @Valid UpdateRosterMemberRequest request) {
        return mapper.toResponse(updateMember.execute(request.toCommand(artistId, rosterMemberId, security.currentUserId())));
    }

    @PostMapping("/{rosterMemberId}/deactivate")
    @Operation(summary = "Desactivar a alguien del equipo", description = "Conserva sus datos.")
    @ApiResponse(responseCode = "200", description = "Desactivado")
    @ApiResponse(responseCode = "404", description = NOT_MINE)
    public RosterMemberResponse deactivate(@PathVariable UUID artistId, @PathVariable UUID rosterMemberId) {
        return mapper.toResponse(deactivateMember.execute(artistId, rosterMemberId, security.currentUserId()));
    }
}
