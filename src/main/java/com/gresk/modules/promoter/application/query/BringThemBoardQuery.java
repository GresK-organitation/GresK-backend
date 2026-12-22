package com.gresk.modules.promoter.application.query;

import java.util.UUID;

/**
 * @param city     en texto libre o como slug; nula o en blanco para la ciudad de la promotora
 * @param minVotes votos activos que tiene que tener un artista para salir
 */
public record BringThemBoardQuery(UUID promoterId, String city, int minVotes, int limit) {}
