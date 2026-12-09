package com.gresk.modules.setlist.infrastructure.web;

import com.gresk.modules.setlist.application.port.in.ConfirmSetlistPort;
import com.gresk.modules.setlist.application.port.in.ProposeSetlistSongPort;
import com.gresk.modules.setlist.application.port.in.UpvoteSetlistSongPort;
import com.gresk.modules.setlist.application.usecase.ConfirmSetlistCommand;
import com.gresk.modules.setlist.application.usecase.GetSetlistUseCase;
import com.gresk.modules.setlist.application.usecase.ProposeSetlistSongCommand;
import com.gresk.modules.setlist.application.usecase.UpvoteSetlistSongCommand;
import com.gresk.modules.setlist.domain.model.Setlist;
import com.gresk.modules.setlist.infrastructure.web.request.ProposeSetlistSongRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/setlists/events/{eventId}")
@RequiredArgsConstructor
@Tag(name = "Setlists", description = "Collaborative post-concert setlist endpoints")
public class SetlistController {

    private final ProposeSetlistSongPort proposeSetlistSongPort;
    private final UpvoteSetlistSongPort  upvoteSetlistSongPort;
    private final ConfirmSetlistPort     confirmSetlistPort;
    private final GetSetlistUseCase      getSetlistUseCase;
    private final SetlistResponseMapper  mapper;

    // ── GET /api/v1/setlists/events/{eventId} ────────────────────────────────

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get the collaborative setlist for an event")
    @ApiResponse(responseCode = "200", description = "Current setlist, ranked by upvotes")
    public ResponseEntity<SetlistResponse> get(
            @PathVariable String eventId,
            @AuthenticationPrincipal String userId) {

        return ResponseEntity.ok(getSetlistUseCase.execute(eventId)
                .map(setlist -> mapper.toResponse(setlist, userId))
                .orElseGet(() -> mapper.emptyResponse(eventId)));
    }

    // ── POST /api/v1/setlists/events/{eventId}/songs ─────────────────────────

    @PostMapping("/songs")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Propose a song for the event's setlist")
    @ApiResponse(responseCode = "201", description = "Song proposed")
    @ApiResponse(responseCode = "422", description = "Setlist is full, confirmed, or invalid song data")
    public ResponseEntity<SetlistResponse> proposeSong(
            @PathVariable String eventId,
            @Valid @RequestBody ProposeSetlistSongRequest request,
            @AuthenticationPrincipal String userId) {

        Setlist setlist = proposeSetlistSongPort.execute(new ProposeSetlistSongCommand(
                eventId, userId, request.artist(), request.track(), request.spotifyTrackId()));
        return ResponseEntity.status(201).body(mapper.toResponse(setlist, userId));
    }

    // ── POST /api/v1/setlists/events/{eventId}/songs/{songId}/upvotes ────────

    @PostMapping("/songs/{songId}/upvotes")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Upvote a proposed song")
    @ApiResponse(responseCode = "200", description = "Upvote registered")
    @ApiResponse(responseCode = "404", description = "Setlist or song not found")
    @ApiResponse(responseCode = "409", description = "User already upvoted this song")
    public ResponseEntity<SetlistResponse> upvoteSong(
            @PathVariable String eventId,
            @PathVariable String songId,
            @AuthenticationPrincipal String userId) {

        Setlist setlist = upvoteSetlistSongPort.execute(
                new UpvoteSetlistSongCommand(eventId, songId, userId));
        return ResponseEntity.ok(mapper.toResponse(setlist, userId));
    }

    // ── POST /api/v1/setlists/events/{eventId}/confirm ───────────────────────

    @PostMapping("/confirm")
    @PreAuthorize("hasRole('PROMOTER')")
    @Operation(summary = "Confirm the setlist as final (promoter action)")
    @ApiResponse(responseCode = "200", description = "Setlist confirmed")
    @ApiResponse(responseCode = "404", description = "No setlist open for this event")
    @ApiResponse(responseCode = "422", description = "Cannot confirm an empty setlist")
    public ResponseEntity<SetlistResponse> confirm(
            @PathVariable String eventId,
            @AuthenticationPrincipal String userId) {

        Setlist setlist = confirmSetlistPort.execute(new ConfirmSetlistCommand(eventId));
        return ResponseEntity.ok(mapper.toResponse(setlist, userId));
    }
}
