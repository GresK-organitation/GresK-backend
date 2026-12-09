package com.gresk.modules.tastemaker.domain.port.out;

import java.util.UUID;

/**
 * Consulta de solo lectura hacia el módulo artist — vive aquí para evitar
 * dependencias inversas.
 * <p>
 * Heurística DÉBIL, no una relación de exclusividad: {@code RosterMember}
 * modela un contacto de representación (agente/manager/booking), no un
 * fichaje. Un artista puede tener varios RosterMember de distintos
 * promotores sin que eso implique nada sobre a quién "pertenece". El
 * resultado de este puerto debe mostrarse en UI como una señal débil
 * ("posible vínculo de representación"), nunca como un conflicto
 * confirmado — ver PublishRecommendationUseCase.
 */
public interface RosterAffiliationPort {
    boolean isArtistRosteredToPromoter(UUID artistId, UUID promoterId);
}
