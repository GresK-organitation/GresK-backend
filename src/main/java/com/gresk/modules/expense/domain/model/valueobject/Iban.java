package com.gresk.modules.expense.domain.model.valueobject;

import com.gresk.modules.expense.domain.exception.InvalidIbanException;

import java.math.BigInteger;
import java.util.Locale;

/** Limpia y comprueba un IBAN (formato y dígitos de control). */
final class Iban {

    private static final BigInteger CHECK_MODULUS = BigInteger.valueOf(97);

    private Iban() {}

    /** @return sin espacios y en mayúsculas; {@code null} si viene vacío */
    static String normalize(String raw) {
        if (raw == null) return null;
        String iban = raw.replaceAll("[\\s-]", "").toUpperCase(Locale.ROOT);
        if (iban.isEmpty()) return null;
        if (!iban.matches("[A-Z]{2}\\d{2}[A-Z0-9]{11,30}") || (iban.startsWith("ES") && iban.length() != 24) || !hasValidCheckDigits(iban)) {
            throw new InvalidIbanException();
        }
        return iban;
    }

    private static boolean hasValidCheckDigits(String iban) {
        StringBuilder digits = new StringBuilder();
        for (char letter : (iban.substring(4) + iban.substring(0, 4)).toCharArray()) {
            digits.append(Character.getNumericValue(letter));
        }
        return new BigInteger(digits.toString()).mod(CHECK_MODULUS).intValue() == 1;
    }
}
