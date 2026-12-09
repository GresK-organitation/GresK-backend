package com.gresk.modules.contract.infrastructure.web;

import com.gresk.modules.contract.domain.exception.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class ContractExceptionHandler {

    @ExceptionHandler(ContractNotFoundException.class)
    ResponseEntity<Map<String, String>> handleNotFound(ContractNotFoundException ex) {
        return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(ContractShowNotOwnedException.class)
    ResponseEntity<Map<String, String>> handleShowNotOwned(ContractShowNotOwnedException ex) {
        return ResponseEntity.status(422).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<Map<String, String>> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.status(422).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(ContractEventNotOwnedException.class)
    ResponseEntity<Map<String, String>> handleEventNotOwned(ContractEventNotOwnedException ex) {
        return ResponseEntity.status(422).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(ContractLinkNotOwnedException.class)
    ResponseEntity<Map<String, String>> handleLinkNotOwned(ContractLinkNotOwnedException ex) {
        return ResponseEntity.status(422).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(ContractNotOwnedException.class)
    ResponseEntity<Map<String, String>> handleNotOwned(ContractNotOwnedException ex) {
        return ResponseEntity.status(403).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(InvalidContractStatusTransitionException.class)
    ResponseEntity<Map<String, String>> handleInvalidTransition(InvalidContractStatusTransitionException ex) {
        return ResponseEntity.status(422).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(ContractAlreadySignedException.class)
    ResponseEntity<Map<String, String>> handleAlreadySigned(ContractAlreadySignedException ex) {
        return ResponseEntity.status(409).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(ContractVersionNotFoundException.class)
    ResponseEntity<Map<String, String>> handleVersionNotFound(ContractVersionNotFoundException ex) {
        return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(ClauseTemplateNotFoundException.class)
    ResponseEntity<Map<String, String>> handleClauseTemplateNotFound(ClauseTemplateNotFoundException ex) {
        return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(ClauseTemplateNotOwnedException.class)
    ResponseEntity<Map<String, String>> handleClauseTemplateNotOwned(ClauseTemplateNotOwnedException ex) {
        return ResponseEntity.status(403).body(Map.of("error", ex.getMessage()));
    }
}
