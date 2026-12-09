package com.gresk.modules.musicdna.infrastructure.web;

import com.gresk.infrastructure.security.SecurityContextService;
import com.gresk.modules.musicdna.application.usecase.GenerateShareableMusicDnaCardUseCase;
import com.gresk.modules.musicdna.application.usecase.GetShareableMusicDnaCardUseCase;
import com.gresk.modules.musicdna.application.usecase.RecordMusicDnaCardSharedUseCase;
import com.gresk.modules.musicdna.domain.exception.MusicDnaNotFoundException;
import com.gresk.modules.musicdna.domain.model.MusicDnaCard;
import com.gresk.modules.user.domain.model.UserId;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@Tag(name = "Music DNA Card", description = "Carta exportable y compartible del ADN Musical")
public class MusicDnaCardController {

    private final GenerateShareableMusicDnaCardUseCase generateCardUseCase;
    private final GetShareableMusicDnaCardUseCase      getCardUseCase;
    private final RecordMusicDnaCardSharedUseCase      recordSharedUseCase;
    private final SecurityContextService               securityContextService;
    private final MusicDnaCardResponseMapper            mapper;

    @PostMapping("/api/v1/users/me/music-dna/card")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Genera (o reutiliza) la carta exportable del ADN Musical propio")
    public ResponseEntity<MusicDnaCardResponse> generate() {
        UserId userId = UserId.of(securityContextService.currentUserId());
        MusicDnaCard card = generateCardUseCase.execute(userId);
        return ResponseEntity.ok(mapper.toResponse(card));
    }

    @GetMapping("/api/v1/music-dna/cards/{shareToken}")
    @Operation(summary = "Vista pública de una carta compartida (sin autenticación)")
    public ResponseEntity<PublicMusicDnaCardResponse> getPublic(@PathVariable String shareToken) {
        return getCardUseCase.execute(shareToken)
                .map(card -> ResponseEntity.ok(mapper.toPublicResponse(card)))
                .orElseThrow(() -> new MusicDnaNotFoundException("Card not found for token: " + shareToken));
    }

    @PostMapping("/api/v1/music-dna/cards/{shareToken}/shares")
    @Operation(summary = "Registra que una carta se compartió por un canal (analítica de growth)")
    public ResponseEntity<Void> recordShare(@PathVariable String shareToken, @Valid @RequestBody ShareCardRequest request) {
        recordSharedUseCase.execute(shareToken, request.channel());
        return ResponseEntity.accepted().build();
    }
}
