package com.gresk.modules.discovery.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

/** No se puede pedir a un artista sin haber dicho en qué ciudad se vive. */
public class FanCityRequiredException extends BusinessRuleException {

    public FanCityRequiredException() {
        super("CITY_REQUIRED_TO_VOTE", "La persona no tiene una ciudad válida en su perfil");
    }
}
