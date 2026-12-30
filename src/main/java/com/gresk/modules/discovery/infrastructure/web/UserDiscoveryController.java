package com.gresk.modules.discovery.infrastructure.web;

import com.gresk.modules.discovery.application.dto.RegisteredDiscovery;
import com.gresk.modules.discovery.application.port.in.collection.ListMyDiscoveriesUseCase;
import com.gresk.modules.discovery.application.port.in.collection.RegisterDiscoveryUseCase;
import com.gresk.modules.discovery.application.port.in.collection.RemoveDiscoverySourceUseCase;
import com.gresk.modules.discovery.domain.model.collection.DiscoverySource;
import com.gresk.modules.discovery.infrastructure.web.dto.RegisterDiscoveryRequest;
import com.gresk.modules.discovery.infrastructure.web.dto.UserDiscoveryResponse;
import com.gresk.modules.discovery.infrastructure.web.mapper.DiscoveryWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.id.ArtistId;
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
@RequestMapping("/api/v1/users/me/discoveries")
@Tag(name = "Mis descubrimientos", description = "Los artistas que he descubierto en Explora")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
public class UserDiscoveryController {

    private final RegisterDiscoveryUseCase registerDiscovery;
    private final RemoveDiscoverySourceUseCase removeSource;
    private final ListMyDiscoveriesUseCase listDiscoveries;
    private final DiscoveryWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping
    @Operation(summary = "Apuntar que he descubierto a un artista", description = "Si ya lo tenía, solo suma la acción.")
    @ApiResponse(responseCode = "200", description = "Ya lo tenía")
    @ApiResponse(responseCode = "201", description = "Es nuevo; `Location` apunta a mis descubrimientos")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "No existe el artista")
    @ApiResponse(responseCode = "429", description = "Ha llegado al máximo de descubrimientos del día")
    public ResponseEntity<UserDiscoveryResponse> register(@Valid @RequestBody RegisterDiscoveryRequest request) {
        RegisteredDiscovery registered = registerDiscovery.execute(currentUser(), ArtistId.of(request.artistId()), request.source());
        UserDiscoveryResponse body = mapper.toResponse(registered.discovery());
        return registered.created() ? ResponseEntity.created(URI.create("/api/v1/users/me/discoveries")).body(body) : ResponseEntity.ok(body);
    }

    @GetMapping
    @Operation(summary = "Los artistas que he descubierto", description = "Los últimos primero, con el sello «Lo viste antes».")
    @ApiResponse(responseCode = "200", description = "Vacío si aún no he descubierto a nadie")
    public PageResponse<UserDiscoveryResponse> list(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listDiscoveries.execute(currentUser(), PageQuery.of(page, size)).map(mapper::toResponse));
    }

    @DeleteMapping("/{artistId}/sources/{source}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Quitar una acción, como «Guardar», de un descubrimiento", description = "El descubrimiento se conserva.")
    @ApiResponse(responseCode = "204", description = "Quitada, o no la tenía")
    public void removeSource(@PathVariable UUID artistId, @PathVariable DiscoverySource source) {
        removeSource.execute(currentUser(), ArtistId.of(artistId), source);
    }

    private UserId currentUser() {
        return UserId.of(security.currentUserId());
    }
}
