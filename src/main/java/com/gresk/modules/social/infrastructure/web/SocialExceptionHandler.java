package com.gresk.modules.social.infrastructure.web;

import com.gresk.modules.social.domain.exception.CannotFollowSelfException;
import com.gresk.modules.social.domain.exception.FollowRequestNotFoundException;
import com.gresk.modules.social.domain.exception.PrivateAccountException;
import com.gresk.modules.social.domain.exception.UserNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class SocialExceptionHandler {

    @ExceptionHandler(CannotFollowSelfException.class)
    ResponseEntity<Map<String, String>> handleCannotFollowSelf(CannotFollowSelfException ex) {
        return ResponseEntity.status(400).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(UserNotFoundException.class)
    ResponseEntity<Map<String, String>> handleUserNotFound(UserNotFoundException ex) {
        return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(FollowRequestNotFoundException.class)
    ResponseEntity<Map<String, String>> handleFollowRequestNotFound(FollowRequestNotFoundException ex) {
        return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(PrivateAccountException.class)
    ResponseEntity<Map<String, String>> handlePrivateAccount(PrivateAccountException ex) {
        return ResponseEntity.status(403).body(Map.of("error", ex.getMessage()));
    }
}
