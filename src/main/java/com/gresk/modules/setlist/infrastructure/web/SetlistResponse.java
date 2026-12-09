package com.gresk.modules.setlist.infrastructure.web;

import java.util.List;

public record SetlistResponse(
        String eventId,
        String status,
        List<SetlistSongResponse> songs
) {}
