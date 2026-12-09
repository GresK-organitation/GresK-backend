package com.gresk.modules.tastemaker.infrastructure.web;

import com.gresk.modules.tastemaker.application.command.CreateRecommendationCommand;
import com.gresk.modules.tastemaker.application.command.InviteTastemakerCommand;
import com.gresk.modules.tastemaker.application.command.PublishRecommendationCommand;
import com.gresk.modules.tastemaker.application.command.RetractRecommendationCommand;
import com.gresk.modules.tastemaker.application.port.in.CreateRecommendationPort;
import com.gresk.modules.tastemaker.application.port.in.InviteTastemakerPort;
import com.gresk.modules.tastemaker.application.port.in.PublishRecommendationPort;
import com.gresk.modules.tastemaker.application.port.in.RetractRecommendationPort;
import com.gresk.modules.tastemaker.application.usecase.FollowTastemakerUseCase;
import com.gresk.modules.tastemaker.application.usecase.GetMyTastemakerProfileUseCase;
import com.gresk.modules.tastemaker.application.usecase.GetRecommendationUseCase;
import com.gresk.modules.tastemaker.application.usecase.GetTastemakerFeedUseCase;
import com.gresk.modules.tastemaker.application.usecase.GetTastemakerProfileUseCase;
import com.gresk.modules.tastemaker.application.usecase.ListFollowedTastemakersUseCase;
import com.gresk.modules.tastemaker.application.usecase.ListRecommendationsByTastemakerUseCase;
import com.gresk.modules.tastemaker.application.usecase.ListTastemakerFollowersUseCase;
import com.gresk.modules.tastemaker.application.usecase.ListTastemakersUseCase;
import com.gresk.modules.tastemaker.application.usecase.RevokeTastemakerUseCase;
import com.gresk.modules.tastemaker.application.usecase.UnfollowTastemakerUseCase;
import com.gresk.modules.tastemaker.domain.model.TastemakerStatus;
import com.gresk.modules.tastemaker.infrastructure.web.request.CreateRecommendationRequest;
import com.gresk.modules.tastemaker.infrastructure.web.request.InviteTastemakerRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Tastemakers", description = "Creadores de gusto y sus recomendaciones — cohorte cerrada por invitación")
public class TastemakerController {

    private final InviteTastemakerPort inviteTastemakerPort;
    private final RevokeTastemakerUseCase revokeTastemakerUseCase;
    private final GetTastemakerProfileUseCase getTastemakerProfileUseCase;
    private final GetMyTastemakerProfileUseCase getMyTastemakerProfileUseCase;
    private final ListTastemakersUseCase listTastemakersUseCase;

    private final FollowTastemakerUseCase followTastemakerUseCase;
    private final UnfollowTastemakerUseCase unfollowTastemakerUseCase;
    private final ListTastemakerFollowersUseCase listTastemakerFollowersUseCase;
    private final ListFollowedTastemakersUseCase listFollowedTastemakersUseCase;

    private final CreateRecommendationPort createRecommendationPort;
    private final PublishRecommendationPort publishRecommendationPort;
    private final RetractRecommendationPort retractRecommendationPort;
    private final GetRecommendationUseCase getRecommendationUseCase;
    private final ListRecommendationsByTastemakerUseCase listRecommendationsByTastemakerUseCase;
    private final GetTastemakerFeedUseCase getTastemakerFeedUseCase;

    private final TastemakerResponseMapper tastemakerMapper;
    private final RecommendationResponseMapper recommendationMapper;

    // ── Perfiles ─────────────────────────────────────────────────────────────

    @PostMapping("/api/v1/tastemakers")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Dar de alta un tastemaker (cohorte cerrada por invitación)")
    public ResponseEntity<TastemakerResponse> invite(@Valid @RequestBody InviteTastemakerRequest request) {
        var profile = inviteTastemakerPort.execute(new InviteTastemakerCommand(
                request.accountId(), request.type(), request.displayName(), request.bio()));
        return ResponseEntity.status(201).body(tastemakerMapper.toResponse(profile));
    }

    @PostMapping("/api/v1/tastemakers/{id}/revoke")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Revocar el estado de tastemaker de un perfil")
    public ResponseEntity<Void> revoke(@PathVariable String id) {
        revokeTastemakerUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/v1/tastemakers/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Ver el perfil público de un tastemaker")
    public ResponseEntity<TastemakerResponse> getById(@PathVariable String id) {
        return ResponseEntity.ok(tastemakerMapper.toResponse(getTastemakerProfileUseCase.execute(id)));
    }

    @GetMapping("/api/v1/users/me/tastemaker-profile")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Ver mi propio perfil de tastemaker, si tengo uno")
    public ResponseEntity<TastemakerResponse> getMine(@AuthenticationPrincipal String accountId) {
        return ResponseEntity.ok(tastemakerMapper.toResponse(getMyTastemakerProfileUseCase.execute(accountId)));
    }

    @GetMapping("/api/v1/tastemakers")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Listar la cohorte de tastemakers por estado")
    public ResponseEntity<List<TastemakerResponse>> list(
            @RequestParam(defaultValue = "VERIFIED") String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        List<TastemakerResponse> responses = listTastemakersUseCase
                .execute(TastemakerStatus.valueOf(status), page, size)
                .stream()
                .map(tastemakerMapper::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    // ── Follow ───────────────────────────────────────────────────────────────

    @PostMapping("/api/v1/tastemakers/{id}/follow")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Seguir a un tastemaker")
    public ResponseEntity<Void> follow(@PathVariable String id, @AuthenticationPrincipal String userId) {
        followTastemakerUseCase.execute(id, userId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/api/v1/tastemakers/{id}/follow")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Dejar de seguir a un tastemaker")
    public ResponseEntity<Void> unfollow(@PathVariable String id, @AuthenticationPrincipal String userId) {
        unfollowTastemakerUseCase.execute(id, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/v1/tastemakers/{id}/followers")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Listar los seguidores de un tastemaker")
    public ResponseEntity<List<String>> listFollowers(
            @PathVariable String id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        List<String> followerIds = listTastemakerFollowersUseCase.execute(id, page, size)
                .stream().map(Object::toString).toList();
        return ResponseEntity.ok(followerIds);
    }

    @GetMapping("/api/v1/users/me/followed-tastemakers")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Listar los tastemakers que sigo")
    public ResponseEntity<List<String>> listFollowed(
            @AuthenticationPrincipal String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        List<String> tastemakerIds = listFollowedTastemakersUseCase.execute(userId, page, size)
                .stream().map(Object::toString).toList();
        return ResponseEntity.ok(tastemakerIds);
    }

    // ── Recomendaciones ──────────────────────────────────────────────────────

    @PostMapping("/api/v1/tastemakers/recommendations")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Crear una recomendación en borrador (requiere ser un tastemaker activo)")
    public ResponseEntity<RecommendationResponse> createRecommendation(
            @Valid @RequestBody CreateRecommendationRequest request,
            @AuthenticationPrincipal String accountId) {
        var recommendation = createRecommendationPort.execute(new CreateRecommendationCommand(
                accountId, request.targetType(), request.targetId(),
                request.note(), request.sponsored(), request.sponsorName()));
        return ResponseEntity.status(201).body(recommendationMapper.toResponse(recommendation));
    }

    @PostMapping("/api/v1/tastemakers/recommendations/{id}/publish")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Publicar una recomendación (calcula el conflicto de interés en el servidor)")
    public ResponseEntity<RecommendationResponse> publishRecommendation(
            @PathVariable String id, @AuthenticationPrincipal String accountId) {
        var recommendation = publishRecommendationPort.execute(new PublishRecommendationCommand(id, accountId));
        return ResponseEntity.ok(recommendationMapper.toResponse(recommendation));
    }

    @PostMapping("/api/v1/tastemakers/recommendations/{id}/retract")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Retirar una recomendación publicada")
    public ResponseEntity<RecommendationResponse> retractRecommendation(
            @PathVariable String id, @AuthenticationPrincipal String accountId) {
        var recommendation = retractRecommendationPort.execute(new RetractRecommendationCommand(id, accountId));
        return ResponseEntity.ok(recommendationMapper.toResponse(recommendation));
    }

    @GetMapping("/api/v1/tastemakers/recommendations/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Ver una recomendación")
    public ResponseEntity<RecommendationResponse> getRecommendation(@PathVariable String id) {
        return ResponseEntity.ok(recommendationMapper.toResponse(getRecommendationUseCase.execute(id)));
    }

    @GetMapping("/api/v1/tastemakers/{id}/recommendations")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Listar las recomendaciones publicadas de un tastemaker")
    public ResponseEntity<List<RecommendationResponse>> listPublishedRecommendations(
            @PathVariable String id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        List<RecommendationResponse> responses = listRecommendationsByTastemakerUseCase
                .executePublished(id, page, size).stream().map(recommendationMapper::toResponse).toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/api/v1/tastemakers/{id}/recommendations/manage")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Vista de gestión del propio tastemaker: todas sus recomendaciones, cualquier estado")
    public ResponseEntity<List<RecommendationResponse>> listOwnRecommendations(
            @PathVariable String id,
            @AuthenticationPrincipal String accountId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        List<RecommendationResponse> responses = listRecommendationsByTastemakerUseCase
                .executeOwn(id, accountId, page, size).stream().map(recommendationMapper::toResponse).toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/api/v1/users/me/tastemaker-feed")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Feed cronológico de recomendaciones de los tastemakers que sigo")
    public ResponseEntity<List<RecommendationResponse>> getFeed(
            @AuthenticationPrincipal String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        List<RecommendationResponse> responses = getTastemakerFeedUseCase.execute(userId, page, size)
                .stream().map(recommendationMapper::toResponse).toList();
        return ResponseEntity.ok(responses);
    }
}
