package com.gresk.modules.tastemaker.domain.model;

/**
 * Quién puede ser un creador de gusto en la cohorte cerrada de v1.
 * No existe en el dominio ningún dato estructurado que vincule un LABEL a
 * sus artistas fichados ni un JOURNALIST/MEDIA_OUTLET a una entidad propia
 * — para esos dos tipos el perfil de tastemaker es la única fuente de
 * verdad, sin cross-reference a otro módulo (ver PublishRecommendationUseCase
 * para las implicaciones en el cálculo de conflicto de interés).
 */
public enum TastemakerType {
    PROMOTER,
    LABEL,
    JOURNALIST,
    LOCAL_ARTIST,
    MEDIA_OUTLET
}
