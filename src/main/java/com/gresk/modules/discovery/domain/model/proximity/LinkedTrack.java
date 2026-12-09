package com.gresk.modules.discovery.domain.model.proximity;

import java.util.Objects;
import java.util.Optional;

/**
 * Canción concreta a la que se vincula un resultado del radar de proximidad, para que el
 * usuario pueda escuchar 30 segundos antes de decidir ir a ver a un artista desconocido.
 * source distingue el origen porque no todo artista emergente tiene Spotify — un artista
 * {@code SizeTier.NO_SPOTIFY} no tiene preview disponible en el MVP (ver {@link #none()}).
 */
public record LinkedTrack(String trackTitle, Optional<String> previewUrl, TrackSource source) {

    public LinkedTrack {
        Objects.requireNonNull(trackTitle, "trackTitle is required");
        Objects.requireNonNull(previewUrl, "previewUrl is required (use Optional.empty())");
        Objects.requireNonNull(source, "source is required");
    }

    public static LinkedTrack ofSpotifyPreview(String trackTitle, String previewUrl) {
        return new LinkedTrack(trackTitle, Optional.ofNullable(previewUrl), TrackSource.SPOTIFY_TOP_TRACK);
    }

    /** Sin canción disponible: la UI no debe prometer "escúchalo", se apoya en foto + texto. */
    public static LinkedTrack none() {
        return new LinkedTrack("", Optional.empty(), TrackSource.NONE);
    }

    public boolean isPlayable() {
        return previewUrl.isPresent();
    }

    public enum TrackSource { SPOTIFY_TOP_TRACK, NONE }
}
