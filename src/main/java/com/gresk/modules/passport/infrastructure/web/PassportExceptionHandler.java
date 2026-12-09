package com.gresk.modules.passport.infrastructure.web;

import com.gresk.modules.passport.domain.exception.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class PassportExceptionHandler {

    @ExceptionHandler(PassportNotFoundException.class)
    ResponseEntity<Map<String, String>> handlePassportNotFound(PassportNotFoundException ex) {
        return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(StampNotFoundException.class)
    ResponseEntity<Map<String, String>> handleStampNotFound(StampNotFoundException ex) {
        return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(StampAlreadyRevokedException.class)
    ResponseEntity<Map<String, String>> handleStampAlreadyRevoked(StampAlreadyRevokedException ex) {
        return ResponseEntity.status(409).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(EventNotFoundForStampException.class)
    ResponseEntity<Map<String, String>> handleEventNotFound(EventNotFoundForStampException ex) {
        return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(EarlyAccessNotConfiguredException.class)
    ResponseEntity<Map<String, String>> handleEarlyAccessNotConfigured(EarlyAccessNotConfiguredException ex) {
        return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(EarlyAccessNotOwnedException.class)
    ResponseEntity<Map<String, String>> handleEarlyAccessNotOwned(EarlyAccessNotOwnedException ex) {
        return ResponseEntity.status(403).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(EarlyAccessNotEligibleException.class)
    ResponseEntity<Map<String, String>> handleEarlyAccessNotEligible(EarlyAccessNotEligibleException ex) {
        return ResponseEntity.status(403).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(EarlyAccessAlreadyRedeemedException.class)
    ResponseEntity<Map<String, String>> handleEarlyAccessAlreadyRedeemed(EarlyAccessAlreadyRedeemedException ex) {
        return ResponseEntity.status(409).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(EarlyAccessQuotaExceededException.class)
    ResponseEntity<Map<String, String>> handleEarlyAccessQuotaExceeded(EarlyAccessQuotaExceededException ex) {
        return ResponseEntity.status(422).body(Map.of("error", ex.getMessage()));
    }
}
