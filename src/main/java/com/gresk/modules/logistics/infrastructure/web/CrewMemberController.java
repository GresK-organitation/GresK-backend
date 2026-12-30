package com.gresk.modules.logistics.infrastructure.web;

import com.gresk.modules.logistics.application.port.in.CreateCrewMemberUseCase;
import com.gresk.modules.logistics.application.port.in.DeactivateCrewMemberUseCase;
import com.gresk.modules.logistics.application.port.in.GetCrewMemberUseCase;
import com.gresk.modules.logistics.application.port.in.ListCrewMembersUseCase;
import com.gresk.modules.logistics.application.port.in.UpdateCrewMemberUseCase;
import com.gresk.modules.logistics.infrastructure.web.dto.CreateCrewMemberRequest;
import com.gresk.modules.logistics.infrastructure.web.dto.CrewMemberResponse;
import com.gresk.modules.logistics.infrastructure.web.dto.UpdateCrewMemberRequest;
import com.gresk.modules.logistics.infrastructure.web.mapper.CrewMemberWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.web.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/logistics/crew-members")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Logística: equipo", description = "Las personas del equipo de la promotora y sus documentos para viajar")
@RequiredArgsConstructor
public class CrewMemberController {

    private final CreateCrewMemberUseCase createCrewMember;
    private final GetCrewMemberUseCase getCrewMember;
    private final ListCrewMembersUseCase listCrewMembers;
    private final UpdateCrewMemberUseCase updateCrewMember;
    private final DeactivateCrewMemberUseCase deactivateCrewMember;
    private final CrewMemberWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping
    @Operation(summary = "Dar de alta a alguien del equipo")
    @ApiResponse(responseCode = "201", description = "La persona, con su dirección en `Location`")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    public ResponseEntity<CrewMemberResponse> create(@Valid @RequestBody CreateCrewMemberRequest request) {
        CrewMemberResponse crewMember = mapper.toResponse(createCrewMember.execute(security.currentUserId(), request.profile()));
        return ResponseEntity.created(URI.create("/api/v1/logistics/crew-members/" + crewMember.id())).body(crewMember);
    }

    @GetMapping
    @Operation(summary = "Mi equipo", description = "Por nombre.")
    @ApiResponse(responseCode = "200", description = "Una página de personas")
    @ApiResponse(responseCode = "400", description = "Página no válida")
    public PageResponse<CrewMemberResponse> list(
            @Parameter(description = "Sin quienes están de baja") @RequestParam(defaultValue = "false") boolean activeOnly,
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Hasta 100") @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listCrewMembers.execute(security.currentUserId(), activeOnly, PageQuery.of(page, size)).map(mapper::toResponse));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Una persona del equipo")
    @ApiResponse(responseCode = "200", description = "La persona, con sus documentos")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public CrewMemberResponse get(@PathVariable UUID id) {
        return mapper.toResponse(getCrewMember.execute(id, security.currentUserId()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Cambiar sus datos y sus documentos",
            description = "Cada documento enviado sustituye al de su mismo tipo. Los de otros tipos se conservan.")
    @ApiResponse(responseCode = "200", description = "La persona actualizada")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "Otra petición la ha cambiado a la vez")
    public CrewMemberResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateCrewMemberRequest request) {
        return mapper.toResponse(updateCrewMember.execute(id, security.currentUserId(), request.profile(), request.toDocuments()));
    }

    @PostMapping("/{id}/deactivate")
    @Operation(summary = "Dar de baja", description = "Sigue en las giras en las que estaba.")
    @ApiResponse(responseCode = "200", description = "La persona, ya de baja")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public CrewMemberResponse deactivate(@PathVariable UUID id) {
        return mapper.toResponse(deactivateCrewMember.execute(id, security.currentUserId()));
    }
}
