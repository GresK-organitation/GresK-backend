package com.gresk.shared.domain;

import com.gresk.shared.domain.exception.ValidationException;

import java.util.Arrays;
import java.util.Collection;
import java.util.EnumSet;
import java.util.Set;

public enum MusicGenre {
    ROCK("spanish-rock"),
    POP("pop"),
    TECHNO("techno"),
    REGGAETON("reggaeton"),
    HIP_HOP("hip-hop"),
    HOUSE("house"),
    INDIE("indie"),
    METAL("metal"),
    TRAP("trap"),
    JAZZ("jazz"),
    CLASSICAL("classical"),
    FLAMENCO("flamenco"),
    R_AND_B("r-n-b"),
    PUNK("punk"),
    LATIN_JAZZ("latin-jazz"),
    ELECTRONIC("electronic"),
    SURPRISE("party");

    private final String spotifyKey;

    MusicGenre(String spotifyKey) {
        this.spotifyKey = spotifyKey;
    }

    public String getSpotifyKey() {
        return spotifyKey;
    }

    public String key() {
        return "genre." + this.name().toLowerCase();
    }

    /**
     * Géneros a partir de los nombres que manda un cliente; {@code null} es ninguno.
     *
     * @throws ValidationException {@code INVALID_GENRE} si alguno no existe
     */
    public static Set<MusicGenre> parseAll(Collection<String> names) {
        Set<MusicGenre> genres = EnumSet.noneOf(MusicGenre.class);
        if (names != null) names.forEach(name -> genres.add(parse(name)));
        return genres;
    }

    private static MusicGenre parse(String name) {
        return Arrays.stream(values()).filter(genre -> genre.name().equals(name)).findFirst()
                .orElseThrow(() -> new ValidationException("INVALID_GENRE", "Unknown music genre"));
    }
}
