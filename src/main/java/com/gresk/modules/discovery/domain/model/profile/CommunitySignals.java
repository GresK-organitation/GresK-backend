package com.gresk.modules.discovery.domain.model.profile;

/**
 * Lo que la comunidad de GresK ha hecho con un artista.
 *
 * @param reviews           las publicadas; las que ha ocultado la moderación no cuentan
 * @param verifiedAttendees personas distintas que han reseñado con una entrada validada
 * @param knownBy           personas distintas que lo han reseñado, apuntado en su diario o votado
 */
public record CommunitySignals(int reviews, int verifiedAttendees, int knownBy) {}
