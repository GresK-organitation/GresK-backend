package com.gresk.modules.ticket.infrastructure.web;

import com.gresk.modules.ticket.domain.exception.*;
import com.gresk.shared.infrastructure.web.DomainProblem;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class TicketExceptionHandler {

    @ExceptionHandler(TicketNotFoundException.class)
    ResponseEntity<Map<String, String>> handleNotFound(TicketNotFoundException ex) {
        return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(UnauthorizedTicketAccessException.class)
    ResponseEntity<Map<String, String>> handleUnauthorized(UnauthorizedTicketAccessException ex) {
        return ResponseEntity.status(403).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(PaymentFailedException.class)
    ProblemDetail handlePaymentFailed(PaymentFailedException ex) {
        return DomainProblem.of(HttpStatus.PAYMENT_REQUIRED, ex);
    }
}
