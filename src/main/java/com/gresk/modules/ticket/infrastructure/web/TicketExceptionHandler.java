package com.gresk.modules.ticket.infrastructure.web;

import com.gresk.modules.ticket.domain.exception.*;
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

    @ExceptionHandler(InvalidTicketStateException.class)
    ResponseEntity<Map<String, String>> handleInvalidState(InvalidTicketStateException ex) {
        return ResponseEntity.status(409).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(DuplicateTicketException.class)
    ResponseEntity<Map<String, String>> handleDuplicate(DuplicateTicketException ex) {
        return ResponseEntity.status(409).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(PaymentFailedException.class)
    ResponseEntity<Map<String, String>> handlePaymentFailed(PaymentFailedException ex) {
        return ResponseEntity.status(402).body(Map.of("error", ex.getMessage()));
    }
}
