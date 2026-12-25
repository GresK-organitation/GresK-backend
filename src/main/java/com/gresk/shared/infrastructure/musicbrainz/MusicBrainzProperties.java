package com.gresk.shared.infrastructure.musicbrainz;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** MusicBrainz exige un user-agent que identifique a quien llama. */
@ConfigurationProperties(prefix = "musicbrainz")
public record MusicBrainzProperties(String apiUrl, String userAgent) {}
