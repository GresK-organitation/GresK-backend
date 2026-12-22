package com.gresk.modules.ticket.domain.model;

import com.gresk.shared.domain.exception.ValidationException;

/** El texto que lleva dentro el código QR de una entrada. */
public record QrCode(String value) {

    public QrCode {
        if (value == null || value.isBlank()) throw new ValidationException("INVALID_QR_CODE", "El código QR no puede estar vacío.");
    }

    public static QrCode of(String value) {
        return new QrCode(value);
    }
}
