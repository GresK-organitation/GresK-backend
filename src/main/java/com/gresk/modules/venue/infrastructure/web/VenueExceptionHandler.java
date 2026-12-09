package com.gresk.modules.venue.infrastructure.web;

import com.gresk.modules.venue.domain.exception.CapacityConfigurationNotFoundException;
import com.gresk.modules.venue.domain.exception.DuplicateCapacityConfigurationException;
import com.gresk.modules.venue.domain.exception.PromoterVenueProfileNotFoundException;
import com.gresk.modules.venue.domain.exception.VenueNotEditableException;
import com.gresk.modules.venue.domain.exception.VenueNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class VenueExceptionHandler {

    @ExceptionHandler(VenueNotFoundException.class)
    ResponseEntity<Map<String, String>> handleNotFound(VenueNotFoundException ex) {
        return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(VenueNotEditableException.class)
    ResponseEntity<Map<String, String>> handleNotEditable(VenueNotEditableException ex) {
        return ResponseEntity.status(403).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(PromoterVenueProfileNotFoundException.class)
    ResponseEntity<Map<String, String>> handleProfileNotFound(PromoterVenueProfileNotFoundException ex) {
        return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(DuplicateCapacityConfigurationException.class)
    ResponseEntity<Map<String, String>> handleDuplicateCapacity(DuplicateCapacityConfigurationException ex) {
        return ResponseEntity.status(409).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(CapacityConfigurationNotFoundException.class)
    ResponseEntity<Map<String, String>> handleCapacityNotFound(CapacityConfigurationNotFoundException ex) {
        return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
    }
}
