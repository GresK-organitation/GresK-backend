package com.gresk.shared.infrastructure.logging;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.classic.spi.IThrowableProxy;
import ch.qos.logback.classic.spi.ThrowableProxyUtil;
import com.gresk.shared.infrastructure.web.TraceId;
import org.springframework.boot.json.JsonWriter;
import org.springframework.boot.logging.structured.StructuredLogFormatter;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Una línea de log en JSON, para el perfil {@code prod}. Los campos están en {@code docs/observability.md}. Tapa lo mismo que los conversores del
 * log en texto: los emails, los tokens y la llave de los enlaces compartidos no salen ni en el mensaje ni en la traza.
 */
public class JsonLogFormatter implements StructuredLogFormatter<ILoggingEvent> {

    private static final Pattern MODULE = Pattern.compile("com\\.gresk\\.(?:modules\\.)?(\\w+)\\..*");

    private final JsonWriter<ILoggingEvent> writer = JsonWriter.<ILoggingEvent>of(members -> {
        members.add("timestamp", ILoggingEvent::getInstant);
        members.add("level", event -> event.getLevel().toString());
        members.add("module", event -> module(event.getLoggerName())).whenNotNull();
        members.add("traceId", event -> event.getMDCPropertyMap().get(TraceId.MDC_KEY)).whenNotNull();
        members.add("user", event -> event.getMDCPropertyMap().get(LogContext.USER)).whenNotNull();
        members.add("message", event -> SensitiveData.mask(event.getFormattedMessage()));
        members.add("logger", ILoggingEvent::getLoggerName);
        members.add("thread", ILoggingEvent::getThreadName);
        members.add("error", event -> className(event.getThrowableProxy())).whenNotNull();
        members.add("stackTrace", event -> stackTrace(event.getThrowableProxy())).whenNotNull();
    }).withNewLineAtEnd();

    @Override
    public String format(ILoggingEvent event) {
        return writer.writeToString(event);
    }

    /** {@code ticket} para {@code com.gresk.modules.ticket…} y {@code shared} para {@code com.gresk.shared…}; las librerías no tienen. */
    static String module(String logger) {
        Matcher matcher = MODULE.matcher(logger);
        return matcher.matches() ? matcher.group(1) : null;
    }

    private static String className(IThrowableProxy error) {
        return error == null ? null : error.getClassName();
    }

    private static String stackTrace(IThrowableProxy error) {
        return error == null ? null : SensitiveData.mask(ThrowableProxyUtil.asString(error));
    }
}
