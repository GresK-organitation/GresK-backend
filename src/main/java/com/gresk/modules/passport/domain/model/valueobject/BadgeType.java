package com.gresk.modules.passport.domain.model.valueobject;

/** MVP: solo 4 badges fijos, sin motor de reglas configurable (ver auditoría de gamificación). */
public enum BadgeType {
    FIRST_CONCERT,
    LOCAL_GUARDIAN,
    NOMAD,
    /** Vio en directo a un artista de nivel "Subsuelo" que había descubierto antes en Explora. */
    EARLY_DISCOVERER
}
