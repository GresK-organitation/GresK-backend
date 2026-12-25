package com.gresk.shared.infrastructure.web;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.gresk.shared.domain.exception.DomainException;
import com.gresk.shared.domain.exception.ErrorCategory;
import com.gresk.shared.infrastructure.ratelimit.RateLimitExceededException;
import com.gresk.shared.infrastructure.web.ProblemDetails.FieldProblem;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.TypeMismatchException;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.List;
import java.util.stream.Collectors;

/**
 * El único {@code @ControllerAdvice} del backend: convierte cualquier excepción en un ProblemDetail (RFC 9457).
 *
 * <p>Las de negocio se tratan por su categoría, así que un módulo nuevo no tiene que tocar esta clase: basta
 * con que sus excepciones extiendan {@link DomainException}. Las propias de Spring MVC las recoge la clase base.
 */
@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private final ProblemDetails problems;

    // ── Negocio ────────────────────────────────────────────────────────────────

    @ExceptionHandler(DomainException.class)
    ProblemDetail handleDomain(DomainException ex, HttpServletRequest request) {
        if (ex.getCategory() == ErrorCategory.EXTERNAL_SERVICE || ex.getCategory() == ErrorCategory.SERVICE_UNAVAILABLE) {
            log.error("Fallo de un servicio externo en {} {}: {}", request.getMethod(), request.getRequestURI(), ex.getCode(), ex);
        }
        return problems.of(ex);
    }

    @ExceptionHandler(RateLimitExceededException.class)
    ResponseEntity<ProblemDetail> handleRateLimit(RateLimitExceededException ex) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .header(HttpHeaders.RETRY_AFTER, String.valueOf(ex.retryAfterSeconds()))
                .body(problems.of(ex));
    }

    // ── Seguridad ──────────────────────────────────────────────────────────────

    /** Lo lanza {@code @PreAuthorize}. Sin sesión, el problema no es el permiso: falta iniciarla. */
    @ExceptionHandler(AccessDeniedException.class)
    ProblemDetail handleAccessDenied(AccessDeniedException ex) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication == null || authentication instanceof AnonymousAuthenticationToken
                ? problems.of(HttpStatus.UNAUTHORIZED, ErrorCodes.AUTHENTICATION_REQUIRED)
                : problems.of(HttpStatus.FORBIDDEN, ErrorCodes.ACCESS_DENIED);
    }

    @ExceptionHandler(AuthenticationException.class)
    ProblemDetail handleAuthentication(AuthenticationException ex) {
        return problems.of(HttpStatus.UNAUTHORIZED, ErrorCodes.AUTHENTICATION_REQUIRED);
    }

    // ── Persistencia ───────────────────────────────────────────────────────────

    @ExceptionHandler(OptimisticLockingFailureException.class)
    ProblemDetail handleConcurrentModification(OptimisticLockingFailureException ex) {
        return problems.of(HttpStatus.CONFLICT, ErrorCodes.CONCURRENT_MODIFICATION);
    }

    /** Ni la respuesta ni el log llevan el SQL: puede incluir datos personales. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail handleDataIntegrity(DataIntegrityViolationException ex, HttpServletRequest request) {
        String constraint = ex.getCause() instanceof org.hibernate.exception.ConstraintViolationException violation
                ? violation.getConstraintName() : "desconocida";
        log.warn("Restricción de base de datos {} en {} {}", constraint, request.getMethod(), request.getRequestURI());
        return problems.of(HttpStatus.CONFLICT, ErrorCodes.DATA_CONFLICT);
    }

    // ── Validación ─────────────────────────────────────────────────────────────

    @ExceptionHandler(ConstraintViolationException.class)
    ProblemDetail handleConstraintViolation(ConstraintViolationException ex) {
        List<FieldProblem> errors = ex.getConstraintViolations().stream()
                .map(v -> new FieldProblem(lastNode(v.getPropertyPath()), v.getMessage()))
                .toList();
        return problems.of(HttpStatus.BAD_REQUEST, ErrorCodes.VALIDATION_FAILED, errors);
    }

    /**
     * Un argumento que no vale: un UUID mal escrito, un valor fuera de un enum o una invariante del dominio que aún
     * no tiene excepción propia. El mensaje es técnico, así que va al log y no a la respuesta.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail handleIllegalArgument(IllegalArgumentException ex, HttpServletRequest request) {
        log.warn("Argumento no válido en {} {}", request.getMethod(), request.getRequestURI(), ex);
        return problems.of(HttpStatus.BAD_REQUEST, ErrorCodes.INVALID_ARGUMENT);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        List<FieldProblem> errors = ex.getBindingResult().getAllErrors().stream()
                .map(e -> new FieldProblem(e instanceof FieldError f ? f.getField() : e.getObjectName(), e.getDefaultMessage()))
                .toList();
        return respond(ex, problems.of(HttpStatus.BAD_REQUEST, ErrorCodes.VALIDATION_FAILED, errors), headers, request);
    }

    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(
            HandlerMethodValidationException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        List<FieldProblem> errors = ex.getParameterValidationResults().stream()
                .flatMap(result -> result.getResolvableErrors().stream()
                        .map(e -> new FieldProblem(fieldOf(e, result.getMethodParameter().getParameterName()), e.getDefaultMessage())))
                .toList();
        return respond(ex, problems.of(HttpStatus.BAD_REQUEST, ErrorCodes.VALIDATION_FAILED, errors), headers, request);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        for (Throwable cause = ex.getCause(); cause != null; cause = cause.getCause()) {
            if (cause instanceof DomainException domain) {   // un value object que valida al construirse
                return respond(ex, problems.of(domain), headers, request);
            }
        }
        if (ex.getCause() instanceof JsonMappingException mapping && !mapping.getPath().isEmpty()) {
            String field = mapping.getPath().stream()
                    .map(ref -> ref.getFieldName() != null ? ref.getFieldName() : "[" + ref.getIndex() + "]")
                    .collect(Collectors.joining(".")).replace(".[", "[");
            return respond(ex, problems.of(HttpStatus.BAD_REQUEST, ErrorCodes.MALFORMED_REQUEST,
                    List.of(new FieldProblem(field, "Valor no válido"))), headers, request);
        }
        return respond(ex, problems.of(HttpStatus.BAD_REQUEST, ErrorCodes.MALFORMED_REQUEST), headers, request);
    }

    @Override
    protected ResponseEntity<Object> handleMissingServletRequestParameter(
            MissingServletRequestParameterException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return respond(ex, missing(ex.getParameterName()), headers, request);
    }

    @Override
    protected ResponseEntity<Object> handleMissingServletRequestPart(
            MissingServletRequestPartException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return respond(ex, missing(ex.getRequestPartName()), headers, request);
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(
            TypeMismatchException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String field = ex instanceof MethodArgumentTypeMismatchException m ? m.getName() : ex.getPropertyName();
        return respond(ex, problems.of(HttpStatus.BAD_REQUEST, ErrorCodes.INVALID_PARAMETER,
                List.of(new FieldProblem(field, "Valor no válido"))), headers, request);
    }

    @Override
    protected ResponseEntity<Object> handleMaxUploadSizeExceededException(
            MaxUploadSizeExceededException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return respond(ex, problems.of(HttpStatus.PAYLOAD_TOO_LARGE, ErrorCodes.FILE_TOO_LARGE), headers, request);
    }

    /** Un formulario con ficheros cortado o mal formado: el fallo es de quien lo envía. */
    @ExceptionHandler(MultipartException.class)
    ProblemDetail handleMultipart(MultipartException ex) {
        return problems.of(HttpStatus.BAD_REQUEST, ErrorCodes.MALFORMED_REQUEST);
    }

    // ── Resto ──────────────────────────────────────────────────────────────────

    /** Las demás excepciones de Spring MVC (ruta que no existe, método no admitido...) llegan aquí. */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (status.is5xxServerError()) {
            log.error("Error {} de Spring MVC", status.value(), ex);
        }
        return super.handleExceptionInternal(ex, problems.of(status, ErrorCodes.of(status)), headers, status, request);
    }

    @ExceptionHandler(Exception.class)
    ProblemDetail handleUnexpected(Exception ex, HttpServletRequest request) {
        log.error("Error no controlado en {} {}", request.getMethod(), request.getRequestURI(), ex);
        return problems.of(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCodes.INTERNAL_ERROR);
    }

    private ResponseEntity<Object> respond(Exception ex, ProblemDetail problem, HttpHeaders headers, WebRequest request) {
        return super.handleExceptionInternal(ex, problem, headers, HttpStatusCode.valueOf(problem.getStatus()), request);
    }

    private ProblemDetail missing(String name) {
        return problems.of(HttpStatus.BAD_REQUEST, ErrorCodes.MISSING_PARAMETER,
                List.of(new FieldProblem(name, "Es obligatorio")));
    }

    private static String fieldOf(MessageSourceResolvable error, String parameter) {
        return error instanceof FieldError f ? f.getField() : parameter;
    }

    private static String lastNode(Path path) {
        String name = "";
        for (Path.Node node : path) {
            name = node.toString();
        }
        return name;
    }
}
