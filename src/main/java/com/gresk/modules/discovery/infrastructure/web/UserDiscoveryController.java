package com.gresk.modules.discovery.infrastructure.web;

import com.gresk.infrastructure.security.SecurityContextService;
import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.discovery.application.dto.UserDiscoveryView;
import com.gresk.modules.discovery.application.usecase.ListMyDiscoveriesService;
import com.gresk.modules.discovery.application.usecase.RegisterDiscoveryService;
import com.gresk.modules.discovery.application.usecase.RemoveDiscoverySourceService;
import com.gresk.modules.discovery.domain.model.valueobject.DiscoverySource;
import com.gresk.modules.user.domain.model.UserId;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users/me/discoveries")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
@Tag(name = "Discovery - Descenso", description = "Registro personal de artistas descubiertos en Explora (\"El Descenso\")")
public class UserDiscoveryController {

    private final RegisterDiscoveryService registerDiscoveryService;
    private final RemoveDiscoverySourceService removeDiscoverySourceService;
    private final ListMyDiscoveriesService listMyDiscoveriesService;
    private final SecurityContextService securityContextService;

    @PostMapping
    @Operation(summary = "Registra (idempotente) el descubrimiento de un artista; 201 si es nuevo, 200 si solo añade fuente")
    public ResponseEntity<UserDiscoveryResponse> register(@Valid @RequestBody RegisterDiscoveryRequest request) {
        UserId userId = currentUser();
        ArtistId artistId = ArtistId.of(request.artistId());
        boolean created = registerDiscoveryService.handle(userId, artistId, request.source());
        UserDiscoveryResponse body = listMyDiscoveriesService.handle(userId).stream()
                .filter(v -> v.artistId().equals(artistId.toString()))
                .findFirst().map(UserDiscoveryResponse::from).orElseThrow();
        return created ? ResponseEntity.status(201).body(body) : ResponseEntity.ok(body);
    }

    @GetMapping
    @Operation(summary = "Mis descubrimientos con tier al descubrir, tier actual y sello \"Lo viste antes\"")
    public ResponseEntity<List<UserDiscoveryResponse>> list() {
        return ResponseEntity.ok(listMyDiscoveriesService.handle(currentUser()).stream()
                .map(UserDiscoveryResponse::from).toList());
    }

    @DeleteMapping("/{artistId}/sources/{source}")
    @Operation(summary = "Quita una fuente (p. ej. SAVE) de un descubrimiento")
    public ResponseEntity<Void> removeSource(@PathVariable String artistId, @PathVariable DiscoverySource source) {
        removeDiscoverySourceService.handle(currentUser(), ArtistId.of(artistId), source);
        return ResponseEntity.noContent().build();
    }

    private UserId currentUser() {
        return UserId.of(securityContextService.currentUserId());
    }
}
