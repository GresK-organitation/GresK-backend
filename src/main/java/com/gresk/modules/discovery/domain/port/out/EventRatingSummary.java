package com.gresk.modules.discovery.domain.port.out;

/** Nota global media y número de reseñas de un evento concreto. */
public record EventRatingSummary(double avgOverall, int reviewCount) {
}
