package com.gresk.modules.setlist.infrastructure.web.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProposeSetlistSongRequest(
        @NotBlank(message = "artist must not be blank")
        @Size(max = 120, message = "artist must not exceed 120 characters")
        String artist,

        @NotBlank(message = "track must not be blank")
        @Size(max = 160, message = "track must not exceed 160 characters")
        String track,

        String spotifyTrackId // nullable
) {}
