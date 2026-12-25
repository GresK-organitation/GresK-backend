package com.gresk.modules.finance.api;

/** La retención que se practica al pagar a un artista. */
public enum WithholdingKind {
    NONE,
    /** IRPF de un artista residente en España. */
    IRPF_DOMESTIC,
    /** Impuesto sobre la renta de no residentes. */
    IRNR_NON_RESIDENT,
    /** Inversión del sujeto pasivo con otro país de la UE: no se retiene nada, pero se deja constancia. */
    EU_REVERSE_CHARGE
}
