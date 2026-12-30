package com.gresk.modules.event.domain.model;

/**
 * Medias de las valoraciones de un evento. Se actualizan sumando o cambiando una sola valoración, sin volver a leer las demás;
 * quien las cambia tiene que haber bloqueado el evento.
 */
public record EventRatingStats(int reviewCount, double avgOverallRating, double avgArtistRating, double avgSoundRating,
                               double avgAmbienceRating, double avgVenueRating, double avgSetlistRating) {

    private static final EventScores NONE = new EventScores(0, 0, 0, 0, 0, 0);

    public static EventRatingStats empty() {
        return new EventRatingStats(0, 0, 0, 0, 0, 0, 0);
    }

    EventRatingStats plus(EventScores scores) {
        return change(reviewCount + 1, NONE, scores);
    }

    EventRatingStats replacing(EventScores before, EventScores after) {
        return reviewCount == 0 ? plus(after) : change(reviewCount, before, after);
    }

    private EventRatingStats change(int count, EventScores before, EventScores after) {
        return new EventRatingStats(count,
                average(avgOverallRating, count, before.overall(), after.overall()),
                average(avgArtistRating, count, before.artist(), after.artist()),
                average(avgSoundRating, count, before.sound(), after.sound()),
                average(avgAmbienceRating, count, before.ambience(), after.ambience()),
                average(avgVenueRating, count, before.venue(), after.venue()),
                average(avgSetlistRating, count, before.setlist(), after.setlist()));
    }

    private double average(double current, int count, int before, int after) {
        return (current * reviewCount - before + after) / count;
    }
}
