package com.gresk.modules.artist.domain.model.profile;

import com.gresk.modules.artist.domain.exception.profile.InvalidArtistContactException;

public record ArtistContact(String value) {

    private static final int MAX_LENGTH = 255;

    public ArtistContact {
        if (value == null || value.isBlank()) {
            throw new InvalidArtistContactException("Indica un contacto del artista");
        }
        value = value.trim();
        if (value.length() > MAX_LENGTH) {
            throw new InvalidArtistContactException(
                    String.format("El contacto no puede superar %d caracteres", MAX_LENGTH));
        }
    }

    public static ArtistContact of(String value) {
        return new ArtistContact(value);
    }

    public static ArtistContact reconstitute(String value) {
        return new ArtistContact(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
