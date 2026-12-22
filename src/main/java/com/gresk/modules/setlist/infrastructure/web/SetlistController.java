package com.gresk.modules.setlist.infrastructure.web;

import com.gresk.modules.setlist.application.command.ConfirmSetlistCommand;
import com.gresk.modules.setlist.application.command.UpvoteSetlistSongCommand;
import com.gresk.modules.setlist.application.port.in.ConfirmSetlistUseCase;
import com.gresk.modules.setlist.application.port.in.GetSetlistUseCase;
import com.gresk.modules.setlist.application.port.in.ProposeSetlistSongUseCase;
import com.gresk.modules.setlist.application.port.in.UpvoteSetlistSongUseCase;
import com.gresk.modules.setlist.infrastructure.web.dto.ProposeSetlistSongRequest;
import com.gresk.modules.setlist.infrastructure.web.dto.SetlistResponse;
import com.gresk.modules.setlist.infrastructure.web.mapper.SetlistWebMapper;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/setlists/events/{eventId}")
@Tag(name = "Setlists", description = "Las canciones de cada concierto, propuestas y votadas por el público")
@RequiredArgsConstructor
public class SetlistController {

    private final GetSetlistUseCase getSetlist;
    private final ProposeSetlistSongUseCase proposeSong;
    private final UpvoteSetlistSongUseCase upvoteSong;
    private final ConfirmSetlistUseCase confirmSetlist;
    private final SetlistWebMapper mapper;
    private final SecurityContextService security;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "El setlist de un concierto")
    @ApiResponse(responseCode = "200", description = "Las canciones, de más a menos votada. Vacío si nadie ha propuesto ninguna")
    public SetlistResponse get(@PathVariable UUID eventId) {
        return getSetlist.execute(eventId).map(setlist -> mapper.toResponse(setlist, security.currentUserId()))
                .orElseGet(() -> mapper.empty(eventId));
    }

    @PostMapping("/songs")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Proponer una canción")
    @ApiResponse(responseCode = "201", description = "El setlist con la canción; `Location` apunta a él")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "No existe el evento")
    @ApiResponse(responseCode = "422", description = "El setlist está cerrado o lleno")
    public ResponseEntity<SetlistResponse> propose(@PathVariable UUID eventId, @Valid @RequestBody ProposeSetlistSongRequest request) {
        UUID userId = security.currentUserId();
        SetlistResponse setlist = mapper.toResponse(proposeSong.execute(request.toCommand(eventId, userId)), userId);
        return ResponseEntity.created(URI.create("/api/v1/setlists/events/" + eventId)).body(setlist);
    }

    @PostMapping("/songs/{songId}/upvotes")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Votar una canción")
    @ApiResponse(responseCode = "200", description = "El setlist con el voto")
    @ApiResponse(responseCode = "404", description = "No existe el setlist o la canción")
    @ApiResponse(responseCode = "409", description = "Ya la había votado")
    @ApiResponse(responseCode = "422", description = "El setlist está cerrado")
    public SetlistResponse upvote(@PathVariable UUID eventId, @PathVariable UUID songId) {
        UUID userId = security.currentUserId();
        return mapper.toResponse(upvoteSong.execute(new UpvoteSetlistSongCommand(eventId, songId, userId)), userId);
    }

    @PostMapping("/confirm")
    @PreAuthorize("hasRole('PROMOTER')")
    @Operation(summary = "Cerrar el setlist de mi concierto")
    @ApiResponse(responseCode = "200", description = "El setlist definitivo")
    @ApiResponse(responseCode = "404", description = "El evento no existe o no es mío, o nadie ha propuesto canciones")
    @ApiResponse(responseCode = "422", description = "Está vacío o ya estaba cerrado")
    public SetlistResponse confirm(@PathVariable UUID eventId) {
        UUID promoterId = security.currentUserId();
        return mapper.toResponse(confirmSetlist.execute(new ConfirmSetlistCommand(eventId, promoterId)), promoterId);
    }
}
