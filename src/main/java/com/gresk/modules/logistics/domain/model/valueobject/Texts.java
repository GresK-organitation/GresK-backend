package com.gresk.modules.logistics.domain.model.valueobject;

import com.gresk.modules.logistics.domain.exception.InvalidLogisticsDataException;

/** Textos que escribe la promotora: sin espacios sobrantes, y {@code null} si están vacíos. */
final class Texts {

    private Texts() {}

    static String optional(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    static String required(String value, String message) {
        if (value == null || value.isBlank()) throw new InvalidLogisticsDataException(message);
        return value.trim();
    }

    static <T> T present(T value, String message) {
        if (value == null) throw new InvalidLogisticsDataException(message);
        return value;
    }
}
