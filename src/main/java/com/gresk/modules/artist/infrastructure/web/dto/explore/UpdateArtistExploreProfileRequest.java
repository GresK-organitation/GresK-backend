package com.gresk.modules.artist.infrastructure.web.dto.explore;

import java.util.List;

public record UpdateArtistExploreProfileRequest(
        Boolean visible, String city, List<String> styleTags, List<String> soundsLike) {
}
