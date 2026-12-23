package com.gresk.modules.discovery.domain.model.profile;

/**
 * Lo que la comunidad de GresK ha hecho con un artista.
 *
 * @param knownBy personas distintas que lo han reseñado, apuntado en su diario o votado
 */
public record CommunitySignals(int reviews, int verifiedAttendees, int knownBy) {}
