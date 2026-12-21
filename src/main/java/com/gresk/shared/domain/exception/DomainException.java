package com.gresk.shared.domain.exception;

import java.util.Map;

/**
 * Raíz de todos los errores de negocio de GresK.
 *
 * <p>El {@code code} es estable: los clientes de la API deciden con él. El texto que ven sale de
 * {@code messages_*.properties} con el código como clave y {@link #getArgs()} como argumentos. Si un código
 * no tiene texto ahí (excepciones que explican casos distintos con un mismo código), se muestra el mensaje
 * de la excepción: en ese caso tiene que estar en español y ser apto para el usuario.
 */
public abstract class DomainException extends RuntimeException {

    private final ErrorCategory category;
    private final String code;
    private final transient Object[] args;

    protected DomainException(ErrorCategory category, String code, String message, Object... args) {
        super(message);
        this.category = category;
        this.code = code;
        this.args = args;
    }

    protected DomainException(ErrorCategory category, String code, String message, Throwable cause) {
        super(message, cause);
        this.category = category;
        this.code = code;
        this.args = new Object[0];
    }

    public ErrorCategory getCategory() {
        return category;
    }

    public String getCode() {
        return code;
    }

    /** Argumentos del texto traducido ({@code {0}}, {@code {1}}...). */
    public Object[] getArgs() {
        return args == null ? new Object[0] : args.clone();
    }

    /** Datos extra que se añaden al cuerpo del error para que el cliente pueda actuar. */
    public Map<String, Object> getDetails() {
        return Map.of();
    }
}
