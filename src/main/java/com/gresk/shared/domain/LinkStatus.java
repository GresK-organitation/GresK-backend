package com.gresk.shared.domain;

/**
 * Estado de vínculo de un elemento (email, contrato…) con una producción.
 * GENERAL distingue "no pertenece a ninguna producción" de "aún sin asignar", para que la cola
 * de pendientes pueda vaciarse de verdad.
 */
public enum LinkStatus {
    UNASSIGNED,
    LINKED,
    GENERAL
}
