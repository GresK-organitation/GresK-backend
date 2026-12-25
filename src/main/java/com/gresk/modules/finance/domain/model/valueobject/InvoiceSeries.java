package com.gresk.modules.finance.domain.model.valueobject;

/** Cada serie lleva su propia numeración. La ley obliga a que las rectificativas tengan la suya (RD 1619/2012, art. 6.1.a). */
public enum InvoiceSeries {
    SALES("INV"),
    RECTIFYING("RECT");

    private final String prefix;

    InvoiceSeries(String prefix) {
        this.prefix = prefix;
    }

    String prefix() {
        return prefix;
    }
}
