package com.gresk.modules.artist.infrastructure.web.dto.explore;

import com.gresk.modules.artist.domain.model.explore.ArtistExploreProfile;

import java.util.List;

/** @param city {@code null} si se usa la de la ficha del artista */
public record ArtistExploreProfileResponse(boolean visible, String city, List<String> styleTags, List<String> soundsLike) {

    public static ArtistExploreProfileResponse of(ArtistExploreProfile profile) {
        return new ArtistExploreProfileResponse(profile.visible(), profile.city(), profile.styleTags(), profile.soundsLike());
    }
}
