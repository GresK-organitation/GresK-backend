package com.gresk.modules.setlist.domain.model;

import com.gresk.modules.setlist.domain.exception.InvalidSetlistException;

/** Artista y título de una canción, sin espacios sobrantes. */
public record SongTitle(String artist, String track) {

    private static final int MAX_ARTIST_LENGTH = 120;
    private static final int MAX_TRACK_LENGTH = 160;

    public SongTitle {
        if (artist == null || artist.isBlank() || track == null || track.isBlank()) {
            throw new InvalidSetlistException("Indica el artista y la canción");
        }
        artist = artist.strip();
        track = track.strip();
        if (artist.length() > MAX_ARTIST_LENGTH || track.length() > MAX_TRACK_LENGTH) {
            throw new InvalidSetlistException("El nombre del artista o de la canción es demasiado largo");
        }
    }
}
