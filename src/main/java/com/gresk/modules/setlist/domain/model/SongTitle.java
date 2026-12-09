package com.gresk.modules.setlist.domain.model;

import com.gresk.modules.setlist.domain.exception.InvalidSetlistException;

import java.util.Objects;

public record SongTitle(String artist, String track) {

    private static final int MAX_ARTIST_LENGTH = 120;
    private static final int MAX_TRACK_LENGTH  = 160;

    public SongTitle {
        Objects.requireNonNull(artist, "artist is required");
        Objects.requireNonNull(track, "track is required");
        if (artist.isBlank() || track.isBlank()) {
            throw new InvalidSetlistException("A song requires both artist and track");
        }
        if (artist.length() > MAX_ARTIST_LENGTH || track.length() > MAX_TRACK_LENGTH) {
            throw new InvalidSetlistException("Artist/track name is too long");
        }
        artist = artist.strip();
        track  = track.strip();
    }

    public static SongTitle of(String artist, String track) {
        return new SongTitle(artist, track);
    }

    public static SongTitle reconstitute(String artist, String track) {
        return new SongTitle(artist, track);
    }
}
