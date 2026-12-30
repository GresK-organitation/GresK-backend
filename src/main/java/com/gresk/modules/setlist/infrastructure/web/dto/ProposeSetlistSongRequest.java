package com.gresk.modules.setlist.infrastructure.web.dto;

import com.gresk.modules.setlist.application.command.ProposeSetlistSongCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record ProposeSetlistSongRequest(
        @NotBlank @Size(max = 120) String artist,
        @NotBlank @Size(max = 160) String track,
        @Size(max = 64) String spotifyTrackId) {

    public ProposeSetlistSongCommand toCommand(UUID eventId, UUID userId) {
        return new ProposeSetlistSongCommand(eventId, userId, artist, track, spotifyTrackId);
    }
}
