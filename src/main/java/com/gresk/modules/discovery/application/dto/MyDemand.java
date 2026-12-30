package com.gresk.modules.discovery.application.dto;

/**
 * El voto de una persona a un artista y cómo va su ciudad.
 *
 * @param citySlug {@code null}, igual que los votos y el puesto, si no ha dicho en qué ciudad vive
 * @param cityRank puesto de su ciudad entre las que más piden al artista; {@code null} si nadie lo pide allí
 */
public record MyDemand(boolean demandedByMe, String citySlug, Long cityVotes, Integer cityRank) {}
