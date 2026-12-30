package com.gresk.modules.email.domain.model.valueobject;

/** Tipo documental de un adjunto. Lo propone una regla por nombre y la promotora puede corregirlo al validar. */
public enum AttachmentKind {
    CONTRATO,
    RIDER,
    LIQUIDACION,
    FACTURA,
    OTRO
}
