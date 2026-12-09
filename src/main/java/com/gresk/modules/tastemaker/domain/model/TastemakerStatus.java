package com.gresk.modules.tastemaker.domain.model;

/**
 * Cohorte cerrada por invitación: no hay flujo de auto-registro, por lo que
 * no existe un estado PENDING alcanzable — un perfil nace directamente
 * VERIFIED cuando un admin lo da de alta (ver InviteTastemakerUseCase) y
 * solo puede pasar a REVOKED.
 */
public enum TastemakerStatus {
    VERIFIED,
    REVOKED
}
