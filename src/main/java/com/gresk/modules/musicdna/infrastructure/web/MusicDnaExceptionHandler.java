package com.gresk.modules.musicdna.infrastructure.web;

import com.gresk.modules.musicdna.domain.exception.MusicDnaEventNotOwnedException;
import com.gresk.modules.musicdna.domain.exception.MusicDnaNotFoundException;
import com.gresk.modules.musicdna.domain.exception.MusicDnaNotShareableException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class MusicDnaExceptionHandler {

    @ExceptionHandler(MusicDnaNotFoundException.class)
    ResponseEntity<Map<String, String>> handleNotFound(MusicDnaNotFoundException ex) {
        return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(MusicDnaNotShareableException.class)
    ResponseEntity<Map<String, String>> handleNotShareable(MusicDnaNotShareableException ex) {
        return ResponseEntity.status(409).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(MusicDnaEventNotOwnedException.class)
    ResponseEntity<Map<String, String>> handleEventNotOwned(MusicDnaEventNotOwnedException ex) {
        return ResponseEntity.status(403).body(Map.of("error", ex.getMessage()));
    }
}
