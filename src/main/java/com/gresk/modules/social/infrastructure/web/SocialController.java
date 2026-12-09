package com.gresk.modules.social.infrastructure.web;

import com.gresk.modules.social.application.dto.FollowOutcome;
import com.gresk.modules.social.application.usecase.AcceptFollowRequestService;
import com.gresk.modules.social.application.usecase.GetFollowStatsService;
import com.gresk.modules.social.application.usecase.ListFollowersService;
import com.gresk.modules.social.application.usecase.ListFollowingService;
import com.gresk.modules.social.application.usecase.ListIncomingFollowRequestsService;
import com.gresk.modules.social.application.usecase.RejectFollowRequestService;
import com.gresk.modules.social.application.usecase.RequestFollowService;
import com.gresk.modules.social.application.usecase.SearchUsersService;
import com.gresk.modules.social.application.usecase.SetAccountPrivacyService;
import com.gresk.modules.social.application.usecase.UnfollowOrWithdrawService;
import com.gresk.modules.social.infrastructure.web.dto.FollowRequestResponse;
import com.gresk.modules.social.infrastructure.web.dto.FollowResponse;
import com.gresk.modules.social.infrastructure.web.dto.FollowStatsResponse;
import com.gresk.modules.social.infrastructure.web.dto.SetPrivacyRequest;
import com.gresk.modules.social.infrastructure.web.dto.UserSearchResultResponse;
import com.gresk.modules.social.infrastructure.web.dto.UserSummaryResponse;
import com.gresk.modules.user.domain.model.UserId;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Tag(name = "Social", description = "Grafo social: búsqueda de usuarios, follow/unfollow y cuentas privadas")
public class SocialController {

    private final SearchUsersService searchUsersService;
    private final RequestFollowService requestFollowService;
    private final UnfollowOrWithdrawService unfollowOrWithdrawService;
    private final AcceptFollowRequestService acceptFollowRequestService;
    private final RejectFollowRequestService rejectFollowRequestService;
    private final ListIncomingFollowRequestsService listIncomingFollowRequestsService;
    private final ListFollowersService listFollowersService;
    private final ListFollowingService listFollowingService;
    private final GetFollowStatsService getFollowStatsService;
    private final SetAccountPrivacyService setAccountPrivacyService;
    private final SocialResponseMapper mapper;

    @GetMapping("/api/v1/users/search")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Buscar usuarios por nombre o ciudad")
    public ResponseEntity<List<UserSearchResultResponse>> search(
            @RequestParam String q,
            @AuthenticationPrincipal String viewerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        List<UserSearchResultResponse> results = searchUsersService.execute(UserId.from(viewerId), q, page, size)
                .stream().map(mapper::toResponse).toList();
        return ResponseEntity.ok(results);
    }

    @PostMapping("/api/v1/users/{userId}/follow")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Seguir a un usuario (directo si es pública, solicitud pendiente si es privada)")
    public ResponseEntity<FollowResponse> follow(@PathVariable UUID userId, @AuthenticationPrincipal String viewerId) {
        FollowOutcome outcome = requestFollowService.execute(UserId.from(viewerId), UserId.of(userId));
        return ResponseEntity.ok(new FollowResponse(outcome.name()));
    }

    @DeleteMapping("/api/v1/users/{userId}/follow")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Dejar de seguir a un usuario, o retirar una solicitud pendiente enviada")
    public ResponseEntity<Void> unfollow(@PathVariable UUID userId, @AuthenticationPrincipal String viewerId) {
        unfollowOrWithdrawService.execute(UserId.from(viewerId), UserId.of(userId));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/v1/users/{userId}/followers")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Listar los seguidores de un usuario (403 si es privado y no eres su follower)")
    public ResponseEntity<List<UserSummaryResponse>> followers(
            @PathVariable UUID userId,
            @AuthenticationPrincipal String viewerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        List<UserSummaryResponse> responses = listFollowersService
                .execute(UserId.from(viewerId), UserId.of(userId), page, size)
                .stream().map(mapper::toResponse).toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/api/v1/users/{userId}/following")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Listar a quién sigue un usuario (403 si es privado y no eres su follower)")
    public ResponseEntity<List<UserSummaryResponse>> following(
            @PathVariable UUID userId,
            @AuthenticationPrincipal String viewerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        List<UserSummaryResponse> responses = listFollowingService
                .execute(UserId.from(viewerId), UserId.of(userId), page, size)
                .stream().map(mapper::toResponse).toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/api/v1/users/{userId}/follow-stats")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Contadores de follow y relación del usuario autenticado con este perfil")
    public ResponseEntity<FollowStatsResponse> followStats(
            @PathVariable UUID userId, @AuthenticationPrincipal String viewerId) {
        var view = getFollowStatsService.execute(UserId.from(viewerId), UserId.of(userId));
        return ResponseEntity.ok(mapper.toResponse(view));
    }

    @GetMapping("/api/v1/users/me/follow-requests")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Listar mis solicitudes de follow pendientes de aprobar")
    public ResponseEntity<List<FollowRequestResponse>> incomingRequests(
            @AuthenticationPrincipal String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        List<FollowRequestResponse> responses = listIncomingFollowRequestsService
                .execute(UserId.from(userId), page, size)
                .stream().map(mapper::toResponse).toList();
        return ResponseEntity.ok(responses);
    }

    @PostMapping("/api/v1/users/{requesterId}/follow-requests/accept")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Aceptar una solicitud de follow entrante")
    public ResponseEntity<Void> acceptRequest(@PathVariable UUID requesterId, @AuthenticationPrincipal String userId) {
        acceptFollowRequestService.execute(UserId.from(userId), UserId.of(requesterId));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/v1/users/{requesterId}/follow-requests/reject")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Rechazar una solicitud de follow entrante")
    public ResponseEntity<Void> rejectRequest(@PathVariable UUID requesterId, @AuthenticationPrincipal String userId) {
        rejectFollowRequestService.execute(UserId.from(userId), UserId.of(requesterId));
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/api/v1/users/me/privacy")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Activar o desactivar la cuenta privada")
    public ResponseEntity<Void> setPrivacy(
            @Valid @RequestBody SetPrivacyRequest request, @AuthenticationPrincipal String userId) {
        setAccountPrivacyService.execute(UserId.from(userId), request.isPrivate());
        return ResponseEntity.noContent().build();
    }
}
