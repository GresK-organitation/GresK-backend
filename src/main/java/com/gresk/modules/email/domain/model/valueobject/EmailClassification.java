package com.gresk.modules.email.domain.model.valueobject;

public enum EmailClassification {
    RIDER,
    CACHE,
    HORARIO,
    CONTRATO,
    LOGISTICA,
    CONFIRMACION,
    CAMBIO,
    /** Liquidaciones de bar, taquilla o evento. */
    LIQUIDACION,
    /** Facturas y albaranes. */
    FACTURA,
    /** Continuación de un hilo ya vinculado a un evento conocido. */
    CONTINUATION,
    OTRO
}
