package com.gresk.shared.domain.exception;

public class DomainException extends RuntimeException {

    private final String code;

    public DomainException(String message) {
        this(null, message);
    }

    public DomainException(String code, String message) {
        super(message);
        this.code = code;
    }

    /** Código estable para los clientes de la API; {@code null} en las excepciones que aún no lo tienen. */
    public String getCode() {
        return code;
    }
}
