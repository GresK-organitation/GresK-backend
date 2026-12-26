package com.gresk.modules.musicdna.infrastructure.web;

import com.gresk.modules.musicdna.application.port.in.GetMyMusicDnaHistoryUseCase;
import com.gresk.modules.musicdna.application.port.in.GetMyMusicDnaUseCase;
import com.gresk.modules.musicdna.application.port.in.GetUserMusicDnaUseCase;
import com.gresk.modules.musicdna.infrastructure.web.dto.UserMusicDnaResponse;
import com.gresk.modules.musicdna.infrastructure.web.mapper.MusicDnaWebMapper;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
@Tag(name = "ADN musical", description = "Cómo vive cada persona la música en directo, en seis dimensiones")
public class MusicDnaController {

    private final GetMyMusicDnaUseCase getMine;
    private final GetUserMusicDnaUseCase getOther;
    private final GetMyMusicDnaHistoryUseCase getHistory;
    private final SecurityContextService security;
    private final MusicDnaWebMapper mapper;

    @GetMapping("/me/music-dna")
    @Operation(summary = "Mi ADN musical")
    @ApiResponse(responseCode = "200", description = "El último calculado; si tiene más de 30 días se recalcula en segundo plano")
    @ApiResponse(responseCode = "204", description = "Todavía no está calculado")
    public ResponseEntity<UserMusicDnaResponse> getMine() {
        return getMine.execute(currentUser()).map(mapper::toResponse).map(ResponseEntity::ok).orElse(ResponseEntity.noContent().build());
    }

    @GetMapping("/{userId}/music-dna")
    @Operation(summary = "El ADN musical de otra persona")
    @ApiResponse(responseCode = "200", description = "Su último ADN calculado")
    @ApiResponse(responseCode = "404", description = "Esa persona no existe o no lo tiene calculado, o su cuenta es privada y no la sigues")
    public UserMusicDnaResponse getOther(@PathVariable UUID userId) {
        return mapper.toResponse(getOther.execute(UserId.of(userId), currentUser()));
    }

    @GetMapping("/me/music-dna/history")
    @Operation(summary = "Cómo ha ido cambiando mi ADN musical")
    @ApiResponse(responseCode = "200", description = "Los últimos cálculos, el más reciente primero")
    public List<UserMusicDnaResponse> getHistory(
            @Parameter(description = "De 1 a 52; fuera de ahí se usa el extremo más cercano") @RequestParam(defaultValue = "12") int limit) {
        return getHistory.execute(currentUser(), limit).stream().map(mapper::toResponse).toList();
    }

    private UserId currentUser() {
        return UserId.of(security.currentUserId());
    }
}
