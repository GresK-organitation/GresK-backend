package com.gresk.modules.finance.domain.model.valueobject;

/** Quien emite, recibe o envía una factura, tal como era ese día. */
public record InvoiceParty(String name, String taxId, String address, String country, String email) {

    /** Si lleva lo que una factura tiene que decir de cada parte: nombre, NIF y domicilio (RD 1619/2012, art. 6). */
    public boolean isIdentified() {
        return hasText(name) && hasText(taxId) && hasText(address);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
