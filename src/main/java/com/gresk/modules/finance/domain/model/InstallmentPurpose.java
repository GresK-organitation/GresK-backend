package com.gresk.modules.finance.domain.model;

public enum InstallmentPurpose {
    /** Anticipo del caché, como el 50 % al firmar. */
    DEPOSIT,
    /** Lo que queda del caché. Lo crea la liquidación al aprobarse. */
    BALANCE
}
