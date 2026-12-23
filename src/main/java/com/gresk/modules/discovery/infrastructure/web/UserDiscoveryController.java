package com.gresk.modules.discovery.infrastructure.web;

import com.gresk.modules.discovery.application.port.in.collection.ListMyDiscoveriesUseCase;
import com.gresk.modules.discovery.application.port.in.collection.RegisterDiscoveryUseCase;
import com.gresk.modules.discovery.application.port.in.collection.RemoveDiscoverySourceUseCase;
import com.gresk.modules.discovery.domain.model.collection.DiscoverySource;
import com.gresk.modules.discovery.infrastructure.web.dto.RegisterDiscoveryRequest;
import com.gresk.modules.discovery.infrastructure.web.dto.UserDiscoveryResponse;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.infrastructure.security.SecurityContextService;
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

    private final RegisterDiscoveryUseCase registerDiscoveryUseCase;
    private final RemoveDiscoverySourceUseCase removeDiscoverySourceUseCase;
    private final ListMyDiscoveriesUseCase listMyDiscoveriesUseCase;
    private final SecurityContextService securityContextService;

    @PostMapping
    @Operation(summary = "Registra (idempotente) el descubrimiento de un artista; 201 si es nuevo, 200 si solo añade fuente")
    public ResponseEntity<UserDiscoveryResponse> register(@Valid @RequestBody RegisterDiscoveryRequest request) {
        UserId userId = currentUser();
        ArtistId artistId = ArtistId.of(request.artistId());
        boolean created = registerDiscoveryUseCase.execute(userId, artistId, request.source());
        UserDiscoveryResponse body = listMyDiscoveriesUseCase.execute(userId).stream()
                .filter(v -> v.artistId().equals(artistId.toString()))
                .findFirst().map(UserDiscoveryResponse::from).orElseThrow();
        return created ? ResponseEntity.status(201).body(body) : ResponseEntity.ok(body);
    }

    @GetMapping
    @Operation(summary = "Mis descubrimientos con tier al descubrir, tier actual y sello \"Lo viste antes\"")
    public ResponseEntity<List<UserDiscoveryResponse>> list() {
        return ResponseEntity.ok(listMyDiscoveriesUseCase.execute(currentUser()).stream()
                .map(UserDiscoveryResponse::from).toList());
    }

    @DeleteMapping("/{artistId}/sources/{source}")
    @Operation(summary = "Quita una fuente (p. ej. SAVE) de un descubrimiento")
    public ResponseEntity<Void> removeSource(@PathVariable String artistId, @PathVariable DiscoverySource source) {
        removeDiscoverySourceUseCase.execute(currentUser(), ArtistId.of(artistId), source);
        return ResponseEntity.noContent().build();
    }

    private UserId currentUser() {
        return UserId.of(securityContextService.currentUserId());
    }
}
