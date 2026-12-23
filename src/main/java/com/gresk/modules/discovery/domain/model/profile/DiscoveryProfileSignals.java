package com.gresk.modules.discovery.domain.model.profile;

/**
 * Los datos con los que se calcula el GresK Score de un artista.
 *
 * @param spotifyPopularity de 0 a 100; {@code null} si no está en Spotify
 * @param demand            votos de «Bring Them» activos
 * @param recentDemand      de ellos, los de las últimas cuatro semanas
 * @param previousDemand    los de las cuatro anteriores
 * @param nextConcert       {@code null} si no tiene ninguno
 */
public record DiscoveryProfileSignals(Integer spotifyPopularity, CommunitySignals community, int demand, long recentDemand,
                                      long previousDemand, NextConcert nextConcert) {}
