package com.gresk.modules.setlist.infrastructure.web.dto;

import java.util.UUID;

public record SetlistSongResponse(UUID songId, String artist, String track, String spotifyTrackId, UUID proposedBy, int upvotes,
                                  boolean upvotedByCurrentUser) {}
