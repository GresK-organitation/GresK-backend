package com.gresk.modules.curation.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

/** La lista no existe, o quien la pide no la puede ver o no es suya. */
public class CuratedListNotFoundException extends NotFoundException {

    public CuratedListNotFoundException() {
        super("CURATED_LIST_NOT_FOUND", "No encontramos esta lista.");
    }
}
