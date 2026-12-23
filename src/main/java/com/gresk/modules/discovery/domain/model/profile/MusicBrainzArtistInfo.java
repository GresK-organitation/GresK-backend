package com.gresk.modules.discovery.domain.model.profile;

public record MusicBrainzArtistInfo(
        String musicBrainzId,
        String country,
        String city,
        Integer beginYear
) {
}
