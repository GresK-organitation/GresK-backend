package com.gresk.modules.show.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

/** A la producción le falta un dato para dar ese paso; el mensaje dice cuál. */
public class IncompleteShowException extends BusinessRuleException {

    public IncompleteShowException(String message) {
        super("INCOMPLETE_SHOW", message);
    }
}
