package com.gresk.modules.setlist.application.usecase;

public record UpvoteSetlistSongCommand(String eventId, String songId, String userId) {}
