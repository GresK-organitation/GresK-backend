package com.gresk.modules.curation.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class CuratedListNotFoundException extends NotFoundException {
    public CuratedListNotFoundException(String message) {
        super("CURATED_LIST_NOT_FOUND", message);
    }
}
