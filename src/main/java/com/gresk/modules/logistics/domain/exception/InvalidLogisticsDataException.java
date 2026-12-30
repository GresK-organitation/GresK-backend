package com.gresk.modules.logistics.domain.exception;

import com.gresk.shared.domain.exception.ValidationException;

/** Un dato de la gira, de su gente o de sus viajes no es válido. El mensaje es para la promotora. */
public class InvalidLogisticsDataException extends ValidationException {

    public InvalidLogisticsDataException(String message) {
        super("INVALID_LOGISTICS_DATA", message);
    }
}
