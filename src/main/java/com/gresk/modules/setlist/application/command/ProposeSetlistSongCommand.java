package com.gresk.modules.setlist.application.command;

import java.util.UUID;

/** @param spotifyTrackId {@code null} si la canción se ha escrito a mano */
public record ProposeSetlistSongCommand(UUID eventId, UUID proposedBy, String artist, String track, String spotifyTrackId) {}
