package com.gresk.modules.rider.api;

/** De qué tipo es lo que pide un rider. */
public enum RiderItemCategory {
    SOUND_PA,
    MICROPHONE,
    BACKLINE,
    LIGHTING,
    STAGE,
    CATERING,
    DRESSING_ROOM,
    DIET,
    ACCOMMODATION,
    TRANSPORT,
    OTHER;

    /** Necesita saber cómo es el escenario. */
    public boolean isTechnical() {
        return switch (this) {
            case SOUND_PA, MICROPHONE, BACKLINE, LIGHTING, STAGE -> true;
            default -> false;
        };
    }

    /** Va en el apartado de hospitalidad; el resto, {@link #OTHER} incluido, en el técnico. */
    public boolean isHospitality() {
        return !isTechnical() && this != OTHER;
    }
}
