package com.gresk.modules.curation.infrastructure.web;

import com.gresk.modules.curation.application.port.in.FollowListUseCase;
import com.gresk.modules.curation.application.port.in.ListFollowedListsUseCase;
import com.gresk.modules.curation.application.port.in.ListListFollowersUseCase;
import com.gresk.modules.curation.application.port.in.UnfollowListUseCase;
import com.gresk.modules.curation.infrastructure.web.dto.CuratedListResponse;
import com.gresk.modules.curation.infrastructure.web.mapper.CuratedListWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.web.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Listas")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
public class ListFollowController {

    private final FollowListUseCase followList;
    private final UnfollowListUseCase unfollowList;
    private final ListListFollowersUseCase listFollowers;
    private final ListFollowedListsUseCase listFollowed;
    private final CuratedListWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping("/lists/{id}/follow")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Seguir una lista", description = "Repetirlo no cambia nada.")
    @ApiResponse(responseCode = "204", description = "La sigo")
    @ApiResponse(responseCode = "404", description = "No existe o no la puedo ver")
    public void follow(@PathVariable UUID id) {
        followList.execute(id, security.currentUserId());
    }

    @DeleteMapping("/lists/{id}/follow")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Dejar de seguir una lista", description = "No falla si no la seguía.")
    @ApiResponse(responseCode = "204", description = "Ya no la sigo")
    public void unfollow(@PathVariable UUID id) {
        unfollowList.execute(id, security.currentUserId());
    }

    @GetMapping("/lists/{id}/followers")
    @Operation(summary = "Quién sigue una lista", description = "Los ids, el último en seguirla primero.")
    @ApiResponse(responseCode = "200", description = "Una página de ids de fans")
    @ApiResponse(responseCode = "404", description = "No existe o no la puedo ver")
    public PageResponse<UUID> followers(@PathVariable UUID id, @RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listFollowers.execute(id, security.currentUserId(), PageQuery.of(page, size)).map(UserId::value));
    }

    @GetMapping("/users/me/following-lists")
    @Operation(summary = "Las listas que sigo", description = "La última que he seguido, primero. Las que ya no puedo ver no salen.")
    @ApiResponse(responseCode = "200", description = "Una página de listas")
    public PageResponse<CuratedListResponse> followed(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listFollowed.execute(security.currentUserId(), PageQuery.of(page, size)).map(mapper::toResponse));
    }
}
