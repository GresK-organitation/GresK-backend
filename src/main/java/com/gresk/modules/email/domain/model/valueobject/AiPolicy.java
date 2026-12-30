package com.gresk.modules.email.domain.model.valueobject;

/**
 * Cuánto se usa la IA.
 *
 * @param confidenceThreshold      seguridad, de 0 a 1, con la que basta la respuesta de una capa barata
 * @param maxAttempts              intentos de clasificar un correo antes de dejarlo para la promotora
 * @param dailyTokensPerPromoter   tokens de Claude, de entrada y de salida, que puede gastar cada promotora al día
 */
public record AiPolicy(double confidenceThreshold, int maxAttempts, long dailyTokensPerPromoter) {}
