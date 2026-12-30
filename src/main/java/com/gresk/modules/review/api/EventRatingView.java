package com.gresk.modules.review.api;

/** Nota global media y número de reseñas de un evento. */
public record EventRatingView(double avgOverall, int reviewCount) {}
