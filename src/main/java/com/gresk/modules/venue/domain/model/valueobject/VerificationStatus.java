package com.gresk.modules.venue.domain.model.valueobject;

public enum VerificationStatus {
    /** Dado de alta por una promotora; los datos técnicos aún no los ha revisado Gresk. */
    PENDING_VERIFICATION,
    /** Revisado por el equipo de Gresk: solo un ADMIN puede modificar su ficha técnica. */
    VERIFIED
}
