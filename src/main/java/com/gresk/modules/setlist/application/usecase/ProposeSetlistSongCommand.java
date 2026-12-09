package com.gresk.modules.setlist.application.usecase;

public record ProposeSetlistSongCommand(
        String eventId,
        String proposedBy,
        String artist,
        String track,
        String spotifyTrackId // nullable
) {}
