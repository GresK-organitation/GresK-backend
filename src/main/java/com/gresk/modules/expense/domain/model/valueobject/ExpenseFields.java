package com.gresk.modules.expense.domain.model.valueobject;

import com.gresk.modules.expense.domain.exception.InvalidExpenseException;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Comprobaciones de los datos que se escriben a mano. */
public final class ExpenseFields {

    private static final int MAX_INTEGER_DIGITS = 9;
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private ExpenseFields() {}

    /** @param what para el mensaje: «previsto», «de la factura»... */
    static BigDecimal amount(BigDecimal value, String what) {
        if (value == null) return null;
        if (value.signum() < 0 || value.precision() - value.scale() > MAX_INTEGER_DIGITS) {
            throw new InvalidExpenseException("El importe " + what + " no es válido.");
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    static BigDecimal rate(BigDecimal value, String what) {
        if (value == null) return null;
        if (value.signum() < 0 || value.compareTo(HUNDRED) > 0) throw new InvalidExpenseException("El " + what + " debe estar entre 0 y 100 %.");
        return value;
    }

    /** Sin espacios alrededor; {@code null} si no hay nada escrito. */
    public static String text(String value, int max) {
        if (value == null || value.isBlank()) return null;
        String clean = value.trim();
        if (clean.length() > max) {
            throw new InvalidExpenseException("Uno de los textos es demasiado largo (máximo " + max + " caracteres).");
        }
        return clean;
    }

    /** Sin contar los decimales: 21 y 21,00 son lo mismo. */
    public static boolean same(BigDecimal a, BigDecimal b) {
        return a == null || b == null ? a == b : a.compareTo(b) == 0;
    }
}
