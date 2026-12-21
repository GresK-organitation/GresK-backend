package com.gresk.modules.expense.domain.service;

import com.gresk.shared.domain.exception.ValidationException;
import java.math.BigInteger;

/** Limpia y comprueba un IBAN (formato y dígitos de control). */
public final class Iban {

    private Iban() {}

    /** @return el IBAN sin espacios y en mayúsculas, o null si viene vacío. */
    public static String normalize(String raw) {
        if (raw == null) return null;
        String iban = raw.replaceAll("[\\s-]", "").toUpperCase();
        if (iban.isEmpty()) return null;
        if (!iban.matches("[A-Z]{2}\\d{2}[A-Z0-9]{11,30}") || (iban.startsWith("ES") && iban.length() != 24) || !checksum(iban)) {
            throw new ValidationException("INVALID_IBAN", "El IBAN no es correcto. Revisa que no falte ni sobre ningún número.");
        }
        return iban;
    }

    private static boolean checksum(String iban) {
        StringBuilder digits = new StringBuilder();
        for (char ch : (iban.substring(4) + iban.substring(0, 4)).toCharArray()) {
            digits.append(Character.getNumericValue(ch));
        }
        return new BigInteger(digits.toString()).mod(BigInteger.valueOf(97)).intValue() == 1;
    }
}
