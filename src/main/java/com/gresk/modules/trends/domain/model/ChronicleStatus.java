package com.gresk.modules.trends.domain.model;

public enum ChronicleStatus {
    /** Como nace: un admin ya dio el visto bueno al medio. */
    PUBLISHED,
    /** Un admin la ha retirado sin rechazar el medio. No vuelve a salir aunque siga en el feed. */
    HIDDEN
}
