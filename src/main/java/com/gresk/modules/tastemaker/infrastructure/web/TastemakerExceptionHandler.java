package com.gresk.modules.tastemaker.infrastructure.web;

import com.gresk.modules.tastemaker.domain.exception.DuplicateTastemakerException;
import com.gresk.modules.tastemaker.domain.exception.InvalidRecommendationException;
import com.gresk.modules.tastemaker.domain.exception.InvalidTastemakerException;
import com.gresk.modules.tastemaker.domain.exception.RecommendationForbiddenException;
import com.gresk.modules.tastemaker.domain.exception.RecommendationNotFoundException;
import com.gresk.modules.tastemaker.domain.exception.TastemakerForbiddenException;
import com.gresk.modules.tastemaker.domain.exception.TastemakerNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class TastemakerExceptionHandler {

    @ExceptionHandler({TastemakerNotFoundException.class, RecommendationNotFoundException.class})
    ResponseEntity<Map<String, String>> handleNotFound(RuntimeException ex) {
        return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler({TastemakerForbiddenException.class, RecommendationForbiddenException.class})
    ResponseEntity<Map<String, String>> handleForbidden(RuntimeException ex) {
        return ResponseEntity.status(403).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(DuplicateTastemakerException.class)
    ResponseEntity<Map<String, String>> handleConflict(DuplicateTastemakerException ex) {
        return ResponseEntity.status(409).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler({InvalidTastemakerException.class, InvalidRecommendationException.class})
    ResponseEntity<Map<String, String>> handleInvalid(RuntimeException ex) {
        return ResponseEntity.status(422).body(Map.of("error", ex.getMessage()));
    }
}
