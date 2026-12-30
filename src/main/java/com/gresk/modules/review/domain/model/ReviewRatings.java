package com.gresk.modules.review.domain.model;

/** Medias de un grupo de reseñas. */
public record ReviewRatings(int reviewCount, double artist, double sound, double ambience, double venue, double setlist,
                            double overall) {}
