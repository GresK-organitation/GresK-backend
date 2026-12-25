package com.gresk.modules.social.infrastructure.web;

import com.gresk.modules.social.application.port.in.AcceptFollowRequestUseCase;
import com.gresk.modules.social.application.port.in.GetAccountPrivacyUseCase;
import com.gresk.modules.social.application.port.in.GetFollowStatsUseCase;
import com.gresk.modules.social.application.port.in.ListFollowRequestsUseCase;
import com.gresk.modules.social.application.port.in.ListFollowersUseCase;
import com.gresk.modules.social.application.port.in.ListFollowingUseCase;
import com.gresk.modules.social.application.port.in.RejectFollowRequestUseCase;
import com.gresk.modules.social.application.port.in.RequestFollowUseCase;
import com.gresk.modules.social.application.port.in.SearchUsersUseCase;
import com.gresk.modules.social.application.port.in.SetAccountPrivacyUseCase;
import com.gresk.modules.social.application.port.in.UnfollowUserUseCase;
import com.gresk.modules.social.infrastructure.web.dto.AccountPrivacyResponse;
import com.gresk.modules.social.infrastructure.web.dto.FollowRequestResponse;
import com.gresk.modules.social.infrastructure.web.dto.FollowResponse;
import com.gresk.modules.social.infrastructure.web.dto.FollowStatsResponse;
import com.gresk.modules.social.infrastructure.web.dto.SetPrivacyRequest;
import com.gresk.modules.social.infrastructure.web.dto.UserSearchResultResponse;
import com.gresk.modules.social.infrastructure.web.dto.UserSummaryResponse;
import com.gresk.modules.social.infrastructure.web.mapper.SocialWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.web.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Social", description = "Seguir a otras personas, solicitudes y cuentas privadas")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
public class SocialController {

    private final SearchUsersUseCase searchUsers;
    private final RequestFollowUseCase requestFollow;
    private final UnfollowUserUseCase unfollowUser;
    private final AcceptFollowRequestUseCase acceptRequest;
    private final RejectFollowRequestUseCase rejectRequest;
    private final ListFollowRequestsUseCase listRequests;
    private final ListFollowersUseCase listFollowers;
    private final ListFollowingUseCase listFollowing;
    private final GetFollowStatsUseCase getStats;
    private final GetAccountPrivacyUseCase getPrivacy;
    private final SetAccountPrivacyUseCase setPrivacy;
    private final SocialWebMapper mapper;
    private final SecurityContextService security;

    @GetMapping("/search")
    @Operation(summary = "Buscar personas por nombre o ciudad", description = "Por orden alfabético. No salgo yo.")
    @ApiResponse(responseCode = "200", description = "Las personas y mi relación con cada una")
    public List<UserSearchResultResponse> search(@Parameter(example = "laura") @RequestParam String q, @RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "20") int size) {
        return searchUsers.execute(security.currentUserId(), q, PageQuery.of(page, size)).stream().map(mapper::toResponse).toList();
    }

    @PostMapping("/{userId}/follow")
    @Operation(summary = "Seguir a una persona", description = "Si su cuenta es privada se le manda una solicitud. Repetirlo no cambia nada.")
    @ApiResponse(responseCode = "200", description = "Cómo ha quedado la relación")
    @ApiResponse(responseCode = "400", description = "Soy yo")
    @ApiResponse(responseCode = "404", description = "No existe")
    public FollowResponse follow(@PathVariable UUID userId) {
        return new FollowResponse(requestFollow.execute(security.currentUserId(), userId));
    }

    @DeleteMapping("/{userId}/follow")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Dejar de seguir o retirar la solicitud", description = "No falla si no había nada que quitar.")
    @ApiResponse(responseCode = "204", description = "Ya no le sigo")
    public void unfollow(@PathVariable UUID userId) {
        unfollowUser.execute(security.currentUserId(), userId);
    }

    @GetMapping("/{userId}/followers")
    @Operation(summary = "Quién sigue a una persona", description = "Los últimos primero.")
    @ApiResponse(responseCode = "200", description = "Una página de personas")
    @ApiResponse(responseCode = "403", description = "La cuenta es privada y no la sigo (`PRIVATE_ACCOUNT`)")
    public PageResponse<UserSummaryResponse> followers(@PathVariable UUID userId, @RequestParam(defaultValue = "0") int page,
                                                       @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listFollowers.followersOf(userId, security.currentUserId(), PageQuery.of(page, size)).map(mapper::toResponse));
    }

    @GetMapping("/{userId}/following")
    @Operation(summary = "A quién sigue una persona", description = "Los últimos primero.")
    @ApiResponse(responseCode = "200", description = "Una página de personas")
    @ApiResponse(responseCode = "403", description = "La cuenta es privada y no la sigo (`PRIVATE_ACCOUNT`)")
    public PageResponse<UserSummaryResponse> following(@PathVariable UUID userId, @RequestParam(defaultValue = "0") int page,
                                                       @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listFollowing.followedBy(userId, security.currentUserId(), PageQuery.of(page, size)).map(mapper::toResponse));
    }

    @GetMapping("/{userId}/follow-stats")
    @Operation(summary = "Seguidores, seguidos y mi relación con una persona", description = "También en las cuentas privadas.")
    @ApiResponse(responseCode = "200", description = "Los contadores")
    public FollowStatsResponse stats(@PathVariable UUID userId) {
        return mapper.toResponse(getStats.execute(security.currentUserId(), userId));
    }

    @GetMapping("/me/follow-requests")
    @Operation(summary = "Solicitudes que esperan mi respuesta", description = "La más reciente primero.")
    @ApiResponse(responseCode = "200", description = "Una página de solicitudes")
    public PageResponse<FollowRequestResponse> requests(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listRequests.execute(security.currentUserId(), PageQuery.of(page, size)).map(mapper::toResponse));
    }

    @PostMapping("/{requesterId}/follow-requests/accept")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Aceptar una solicitud")
    @ApiResponse(responseCode = "204", description = "Ya me sigue")
    @ApiResponse(responseCode = "404", description = "No hay ninguna pendiente de esa persona")
    public void accept(@PathVariable UUID requesterId) {
        acceptRequest.accept(security.currentUserId(), requesterId);
    }

    @PostMapping("/{requesterId}/follow-requests/reject")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Rechazar una solicitud")
    @ApiResponse(responseCode = "204", description = "Rechazada")
    @ApiResponse(responseCode = "404", description = "No hay ninguna pendiente de esa persona")
    public void reject(@PathVariable UUID requesterId) {
        rejectRequest.reject(security.currentUserId(), requesterId);
    }

    @GetMapping("/me/privacy")
    @Operation(summary = "Ver si mi cuenta es privada")
    @ApiResponse(responseCode = "200", description = "Privada o pública")
    public AccountPrivacyResponse privacy() {
        return new AccountPrivacyResponse(getPrivacy.isPrivate(security.currentUserId()));
    }

    @PutMapping("/me/privacy")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Hacer privada o pública mi cuenta")
    @ApiResponse(responseCode = "204", description = "Guardado")
    @ApiResponse(responseCode = "400", description = "Falta `isPrivate`")
    public void privacy(@Valid @RequestBody SetPrivacyRequest request) {
        setPrivacy.execute(security.currentUserId(), request.isPrivate());
    }
}
