package com.gresk.modules.discovery.infrastructure.web;

import com.gresk.modules.discovery.domain.exception.ArtistDiscoveryProfileNotFoundException;
import com.gresk.modules.discovery.domain.exception.ArtistNotEligibleForDemandException;
import com.gresk.modules.discovery.domain.exception.DailyDiscoveryCapExceededException;
import com.gresk.modules.discovery.domain.exception.DemandVoteRateLimitExceededException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class DiscoveryExceptionHandler {

    @ExceptionHandler(ArtistDiscoveryProfileNotFoundException.class)
    ResponseEntity<Map<String, String>> handleNotFound(ArtistDiscoveryProfileNotFoundException ex) {
        return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(DemandVoteRateLimitExceededException.class)
    ResponseEntity<Map<String, String>> handleRateLimit(DemandVoteRateLimitExceededException ex) {
        return ResponseEntity.status(429).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(DailyDiscoveryCapExceededException.class)
    ResponseEntity<Map<String, String>> handleDiscoveryCap(DailyDiscoveryCapExceededException ex) {
        return ResponseEntity.status(429).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(ArtistNotEligibleForDemandException.class)
    ResponseEntity<Map<String, String>> handleNotEligible(ArtistNotEligibleForDemandException ex) {
        return ResponseEntity.status(409).body(Map.of("error", ex.getMessage()));
    }
}
