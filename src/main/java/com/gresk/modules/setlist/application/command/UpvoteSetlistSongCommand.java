package com.gresk.modules.setlist.application.command;

import java.util.UUID;

public record UpvoteSetlistSongCommand(UUID eventId, UUID songId, UUID userId) {}
