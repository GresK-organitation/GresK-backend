package com.gresk.shared.infrastructure.web;

import com.gresk.shared.domain.exception.DomainException;
import com.gresk.shared.domain.exception.ErrorCategory;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.List;
import java.util.Locale;

/**
 * Construye el cuerpo de todos los errores de la API (RFC 9457). Además de los campos del estándar lleva
 * {@code code} (estable), {@code traceId} y, si falla la validación, {@code errors}.
 *
 * <p>Lo usan {@link GlobalExceptionHandler} y los puntos de entrada de Spring Security, que responden antes
 * de llegar a los controllers.
 */
@Component
@RequiredArgsConstructor
public class ProblemDetails {

    private final MessageSource messages;

    /** Un campo que no ha pasado la validación. */
    public record FieldProblem(String field, String message) {}

    /** Error con el texto que tenga {@code code} en {@code messages_*.properties}. */
    public ProblemDetail of(HttpStatusCode status, String code) {
        return build(status, code, text(code, "No se pudo completar la acción."));
    }

    public ProblemDetail of(HttpStatusCode status, String code, List<FieldProblem> errors) {
        ProblemDetail problem = of(status, code);
        problem.setProperty("errors", errors);
        return problem;
    }

    public ProblemDetail of(DomainException ex) {
        ProblemDetail problem = build(statusOf(ex.getCategory()), ex.getCode(),
                text(ex.getCode(), ex.getMessage(), ex.getArgs()));
        ex.getDetails().forEach(problem::setProperty);
        return problem;
    }

    static HttpStatus statusOf(ErrorCategory category) {
        return switch (category) {
            case VALIDATION -> HttpStatus.BAD_REQUEST;
            case UNAUTHORIZED -> HttpStatus.UNAUTHORIZED;
            case PAYMENT_REQUIRED -> HttpStatus.PAYMENT_REQUIRED;
            case FORBIDDEN -> HttpStatus.FORBIDDEN;
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case CONFLICT -> HttpStatus.CONFLICT;
            case GONE -> HttpStatus.GONE;
            case BUSINESS_RULE -> HttpStatus.UNPROCESSABLE_ENTITY;
            case RATE_LIMITED -> HttpStatus.TOO_MANY_REQUESTS;
            case EXTERNAL_SERVICE -> HttpStatus.BAD_GATEWAY;
            case SERVICE_UNAVAILABLE -> HttpStatus.SERVICE_UNAVAILABLE;
        };
    }

    private ProblemDetail build(HttpStatusCode status, String code, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setType(URI.create("urn:gresk:error:" + code.toLowerCase(Locale.ROOT).replace('_', '-')));
        problem.setTitle(text("title." + status.value(), text("title.default", "Error")));
        problem.setProperty("code", code);
        problem.setProperty("traceId", TraceId.current());
        return problem;
    }

    private String text(String key, String fallback, Object... args) {
        return messages.getMessage(key, args, fallback, LocaleContextHolder.getLocale());
    }
}
