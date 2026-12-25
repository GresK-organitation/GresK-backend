package com.gresk.support;

import com.gresk.shared.infrastructure.config.I18nConfig;
import com.gresk.shared.infrastructure.web.GlobalExceptionHandler;
import com.gresk.shared.infrastructure.web.ProblemDetails;

/** El tratamiento de errores real, para los tests de controllers con {@code standaloneSetup}. */
public final class ErrorHandling {

    private ErrorHandling() {}

    public static GlobalExceptionHandler advice() {
        return new GlobalExceptionHandler(new ProblemDetails(I18nConfig.messageSource()));
    }
}
