package com.gresk.shared.infrastructure.logging;

import ch.qos.logback.classic.spi.IThrowableProxy;
import org.springframework.boot.logging.logback.ExtendedWhitespaceThrowableProxyConverter;

/** La traza de una excepción con los datos sensibles tapados: el mensaje de una librería puede llevarlos. */
public class MaskingThrowableConverter extends ExtendedWhitespaceThrowableProxyConverter {

    @Override
    protected String throwableProxyToString(IThrowableProxy proxy) {
        return SensitiveData.mask(super.throwableProxyToString(proxy));
    }
}
