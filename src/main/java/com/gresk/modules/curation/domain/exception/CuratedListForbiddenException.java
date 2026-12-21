package com.gresk.modules.curation.domain.exception;

import com.gresk.shared.domain.exception.ForbiddenException;

public class CuratedListForbiddenException extends ForbiddenException {
    public CuratedListForbiddenException(String message) {
        super("CURATED_LIST_FORBIDDEN", message);
    }
}
