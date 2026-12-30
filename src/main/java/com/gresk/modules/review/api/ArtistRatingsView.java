package com.gresk.modules.review.api;

/** Medias de cada nota de las reseñas de un artista; todas a cero si aún no tiene. */
public record ArtistRatingsView(int reviewCount, double avgArtist, double avgSound, double avgAmbience, double avgVenue,
                                double avgSetlist, double avgOverall) {}
