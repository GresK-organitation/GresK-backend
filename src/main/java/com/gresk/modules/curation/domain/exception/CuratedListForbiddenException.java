package com.gresk.modules.curation.domain.exception;

import com.gresk.shared.domain.exception.ForbiddenException;

/** La lista es de otra persona. */
public class CuratedListForbiddenException extends ForbiddenException {

    public CuratedListForbiddenException() {
        super("CURATED_LIST_FORBIDDEN", "No tienes acceso a esta lista.");
    }
}
