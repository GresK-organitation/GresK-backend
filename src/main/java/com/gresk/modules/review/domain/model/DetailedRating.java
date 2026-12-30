package com.gresk.modules.review.domain.model;

/** Las cinco notas que pone quien valora un concierto. */
public record DetailedRating(Rating artist, Rating sound, Rating ambience, Rating venue, Rating setlist) {

    public static DetailedRating of(int artist, int sound, int ambience, int venue, int setlist) {
        return new DetailedRating(new Rating(artist), new Rating(sound), new Rating(ambience), new Rating(venue), new Rating(setlist));
    }

    /** La nota global: la media de las cinco, redondeada. */
    public Rating overall() {
        return new Rating((int) Math.round(
                (artist.value() + sound.value() + ambience.value() + venue.value() + setlist.value()) / 5.0));
    }
}
