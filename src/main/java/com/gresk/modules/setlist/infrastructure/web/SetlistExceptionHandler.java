package com.gresk.modules.setlist.infrastructure.web;

import com.gresk.modules.setlist.domain.exception.InvalidSetlistException;
import com.gresk.modules.setlist.domain.exception.SetlistNotFoundException;
import com.gresk.modules.setlist.domain.exception.SetlistSongNotFoundException;
import com.gresk.modules.setlist.domain.exception.SongAlreadyUpvotedException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class SetlistExceptionHandler {

    @ExceptionHandler({SetlistNotFoundException.class, SetlistSongNotFoundException.class})
    ResponseEntity<Map<String, String>> handleNotFound(RuntimeException ex) {
        return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(SongAlreadyUpvotedException.class)
    ResponseEntity<Map<String, String>> handleConflict(SongAlreadyUpvotedException ex) {
        return ResponseEntity.status(409).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(InvalidSetlistException.class)
    ResponseEntity<Map<String, String>> handleInvalid(InvalidSetlistException ex) {
        return ResponseEntity.status(422).body(Map.of("error", ex.getMessage()));
    }
}
