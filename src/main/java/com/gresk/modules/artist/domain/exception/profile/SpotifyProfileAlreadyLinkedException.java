package com.gresk.modules.artist.domain.exception.profile;

import com.gresk.shared.domain.exception.ConflictException;

public class SpotifyProfileAlreadyLinkedException extends ConflictException {

    public SpotifyProfileAlreadyLinkedException(String spotifyArtistId) {
        super("SPOTIFY_PROFILE_ALREADY_LINKED", "Another artist is already linked to this Spotify profile: " + spotifyArtistId);
    }
}
