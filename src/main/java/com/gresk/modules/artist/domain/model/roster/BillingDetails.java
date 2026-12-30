package com.gresk.modules.artist.domain.model.roster;

import com.gresk.modules.artist.domain.exception.roster.InvalidBillingDetailsException;

/** Datos de facturación, en texto libre: aquí no se factura, solo se guardan a mano. Vacíos si no se han indicado. */
public record BillingDetails(String legalName, String taxId, String address, String iban) {

    private static final int MAX_LENGTH = 255;

    public BillingDetails {
        legalName = clean(legalName, "La razón social");
        taxId = clean(taxId, "El NIF");
        address = clean(address, "La dirección de facturación");
        iban = clean(iban, "El IBAN");
    }

    private static String clean(String value, String field) {
        if (value == null) return "";
        String trimmed = value.trim();
        if (trimmed.length() > MAX_LENGTH) {
            throw new InvalidBillingDetailsException(field + " no puede superar " + MAX_LENGTH + " caracteres");
        }
        return trimmed;
    }
}
