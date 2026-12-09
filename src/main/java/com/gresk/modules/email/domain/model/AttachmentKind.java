package com.gresk.modules.email.domain.model;

/** Tipo documental de un adjunto. Lo propone una regla por nombre y la promotora puede corregirlo al validar. */
public enum AttachmentKind {
    CONTRATO,
    RIDER,
    LIQUIDACION,
    FACTURA,
    OTRO
}
