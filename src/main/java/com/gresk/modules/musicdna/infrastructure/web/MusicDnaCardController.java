package com.gresk.modules.musicdna.infrastructure.web;

import com.gresk.modules.musicdna.application.port.in.GenerateMusicDnaCardUseCase;
import com.gresk.modules.musicdna.application.port.in.GetSharedMusicDnaCardUseCase;
import com.gresk.modules.musicdna.application.port.in.RecordMusicDnaCardShareUseCase;
import com.gresk.modules.musicdna.infrastructure.web.dto.MusicDnaCardResponse;
import com.gresk.modules.musicdna.infrastructure.web.dto.ShareMusicDnaCardRequest;
import com.gresk.modules.musicdna.infrastructure.web.dto.SharedMusicDnaCardResponse;
import com.gresk.modules.musicdna.infrastructure.web.mapper.MusicDnaCardWebMapper;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Carta del ADN musical", description = "La imagen del ADN musical que se comparte fuera de la app")
public class MusicDnaCardController {

    private final GenerateMusicDnaCardUseCase generate;
    private final GetSharedMusicDnaCardUseCase getShared;
    private final RecordMusicDnaCardShareUseCase recordShare;
    private final SecurityContextService security;
    private final MusicDnaCardWebMapper mapper;

    @PostMapping("/api/v1/users/me/music-dna/card")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Genera mi carta, o devuelve la que ya hay si el ADN no ha cambiado")
    @ApiResponse(responseCode = "200", description = "La carta, lista para compartir")
    @ApiResponse(responseCode = "409", description = "Aún no hay bastantes conciertos documentados (`MUSIC_DNA_NOT_SHAREABLE`)")
    public MusicDnaCardResponse generate() {
        return mapper.toResponse(generate.execute(UserId.of(security.currentUserId())));
    }

    @GetMapping("/api/v1/music-dna/cards/{shareToken}")
    @Operation(summary = "Una carta compartida, sin iniciar sesión")
    @ApiResponse(responseCode = "200", description = "La imagen y la frase resumen, sin decir de quién es")
    @ApiResponse(responseCode = "404", description = "No hay ninguna carta con ese enlace")
    public SharedMusicDnaCardResponse getShared(@PathVariable String shareToken) {
        return mapper.toSharedResponse(getShared.execute(shareToken));
    }

    @PostMapping("/api/v1/music-dna/cards/{shareToken}/shares")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Operation(summary = "Apunta que se ha compartido una carta, sin iniciar sesión")
    @ApiResponse(responseCode = "202", description = "Apuntado; una vez por canal y día")
    @ApiResponse(responseCode = "400", description = "El canal no es ninguno de los admitidos")
    @ApiResponse(responseCode = "404", description = "No hay ninguna carta con ese enlace")
    @ApiResponse(responseCode = "429", description = "Demasiadas peticiones desde la misma IP")
    public void recordShare(@PathVariable String shareToken, @Valid @RequestBody ShareMusicDnaCardRequest request) {
        recordShare.execute(shareToken, request.toChannel());
    }
}
