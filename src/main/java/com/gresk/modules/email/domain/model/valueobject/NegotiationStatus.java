package com.gresk.modules.email.domain.model.valueobject;

/** Situación global de una negociación: abierta, cerrada de acuerdo, parada o no concluyente. */
public enum NegotiationStatus {
    OPEN,
    AGREED,
    STALLED,
    UNKNOWN
}
