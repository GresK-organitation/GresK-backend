package com.gresk.shared.domain.exception;

/** Un importe negativo, sin moneda válida, o una cuenta entre monedas distintas. */
public class InvalidMoneyException extends ValidationException {
    public InvalidMoneyException(String message) {
        super("INVALID_MONEY", message);
    }
}
