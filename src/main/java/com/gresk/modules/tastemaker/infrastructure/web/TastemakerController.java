package com.gresk.modules.tastemaker.infrastructure.web;

import com.gresk.modules.tastemaker.application.command.InviteTastemakerCommand;
import com.gresk.modules.tastemaker.application.port.in.FollowTastemakerUseCase;
import com.gresk.modules.tastemaker.application.port.in.GetMyTastemakerProfileUseCase;
import com.gresk.modules.tastemaker.application.port.in.GetTastemakerUseCase;
import com.gresk.modules.tastemaker.application.port.in.InviteTastemakerUseCase;
import com.gresk.modules.tastemaker.application.port.in.ListFollowedTastemakersUseCase;
import com.gresk.modules.tastemaker.application.port.in.ListTastemakerFollowersUseCase;
import com.gresk.modules.tastemaker.application.port.in.ListTastemakersUseCase;
import com.gresk.modules.tastemaker.application.port.in.RevokeTastemakerUseCase;
import com.gresk.modules.tastemaker.application.port.in.UnfollowTastemakerUseCase;
import com.gresk.modules.tastemaker.domain.model.TastemakerId;
import com.gresk.modules.tastemaker.domain.model.TastemakerProfile;
import com.gresk.modules.tastemaker.domain.model.TastemakerStatus;
import com.gresk.modules.tastemaker.infrastructure.web.dto.InviteTastemakerRequest;
import com.gresk.modules.tastemaker.infrastructure.web.dto.TastemakerResponse;
import com.gresk.modules.tastemaker.infrastructure.web.mapper.TastemakerWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.web.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Creadores", description = "Perfiles de creadores, solo por invitación, y quién les sigue")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
public class TastemakerController {

    private final InviteTastemakerUseCase inviteTastemaker;
    private final RevokeTastemakerUseCase revokeTastemaker;
    private final ListTastemakersUseCase listTastemakers;
    private final GetTastemakerUseCase getTastemaker;
    private final GetMyTastemakerProfileUseCase getMine;
    private final FollowTastemakerUseCase followTastemaker;
    private final UnfollowTastemakerUseCase unfollowTastemaker;
    private final ListTastemakerFollowersUseCase listFollowers;
    private final ListFollowedTastemakersUseCase listFollowed;
    private final TastemakerWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping("/tastemakers")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Invitar a un creador", description = "El perfil nace verificado.")
    @ApiResponse(responseCode = "201", description = "Creado; `Location` apunta a su perfil")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "La cuenta no existe")
    @ApiResponse(responseCode = "409", description = "La cuenta ya tiene un perfil de creador")
    @ApiResponse(responseCode = "422", description = "Se le invita como promotora y no lo es")
    public ResponseEntity<TastemakerResponse> invite(@Valid @RequestBody InviteTastemakerRequest request) {
        TastemakerProfile tastemaker = inviteTastemaker.execute(new InviteTastemakerCommand(request.accountId(), request.type(),
                request.displayName(), request.bio()));
        return ResponseEntity.created(URI.create("/api/v1/tastemakers/" + tastemaker.getId().value())).body(mapper.toResponse(tastemaker));
    }

    @PostMapping("/tastemakers/{id}/revoke")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Retirar el perfil de un creador")
    @ApiResponse(responseCode = "204", description = "Retirado")
    @ApiResponse(responseCode = "404", description = "No existe")
    @ApiResponse(responseCode = "422", description = "Ya estaba retirado")
    public void revoke(@PathVariable UUID id) {
        revokeTastemaker.execute(id);
    }

    @GetMapping("/tastemakers")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Los creadores por estado", description = "El más nuevo primero.")
    @ApiResponse(responseCode = "200", description = "Una página de creadores")
    public PageResponse<TastemakerResponse> list(@RequestParam(defaultValue = "VERIFIED") TastemakerStatus status,
                                         @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listTastemakers.execute(status, PageQuery.of(page, size)).map(mapper::toResponse));
    }

    @GetMapping("/tastemakers/{id}")
    @Operation(summary = "El perfil de un creador")
    @ApiResponse(responseCode = "200", description = "El perfil")
    @ApiResponse(responseCode = "404", description = "No existe")
    public TastemakerResponse get(@PathVariable UUID id) {
        return mapper.toResponse(getTastemaker.execute(id));
    }

    @GetMapping("/users/me/tastemaker-profile")
    @Operation(summary = "Mi perfil de creador")
    @ApiResponse(responseCode = "200", description = "El perfil")
    @ApiResponse(responseCode = "404", description = "No soy creador")
    public TastemakerResponse mine() {
        return mapper.toResponse(getMine.execute(security.currentUserId()));
    }

    @PostMapping("/tastemakers/{id}/follow")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Seguir a un creador", description = "Repetirlo no cambia nada.")
    @ApiResponse(responseCode = "204", description = "Le sigo")
    @ApiResponse(responseCode = "403", description = "Ya no está en activo")
    @ApiResponse(responseCode = "404", description = "No existe")
    public void follow(@PathVariable UUID id) {
        followTastemaker.execute(id, security.currentUserId());
    }

    @DeleteMapping("/tastemakers/{id}/follow")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Dejar de seguir a un creador", description = "No falla si no le seguía.")
    @ApiResponse(responseCode = "204", description = "Ya no le sigo")
    public void unfollow(@PathVariable UUID id) {
        unfollowTastemaker.execute(id, security.currentUserId());
    }

    @GetMapping("/tastemakers/{id}/followers")
    @Operation(summary = "Quién sigue a un creador", description = "Los ids, el último en seguirle primero.")
    @ApiResponse(responseCode = "200", description = "Una página de ids de fans")
    public PageResponse<UUID> followers(@PathVariable UUID id, @RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listFollowers.execute(id, PageQuery.of(page, size)).map(UserId::value));
    }

    @GetMapping("/users/me/followed-tastemakers")
    @Operation(summary = "Los creadores a los que sigo", description = "Los ids, el último que he seguido primero.")
    @ApiResponse(responseCode = "200", description = "Una página de ids de creadores")
    public PageResponse<UUID> followed(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listFollowed.execute(security.currentUserId(), PageQuery.of(page, size)).map(TastemakerId::value));
    }
}
