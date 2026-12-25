package com.gresk.modules.promoter.infrastructure.web.dto;

import com.gresk.modules.promoter.domain.model.RecentArtist;

import java.util.UUID;

public record RecentArtistResponse(UUID id, String name, String imageUrl) {

    public static RecentArtistResponse from(RecentArtist artist) {
        return new RecentArtistResponse(artist.id(), artist.name(), artist.imageUrl());
    }
}
