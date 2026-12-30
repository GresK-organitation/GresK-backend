package com.gresk.modules.curation.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

/** La reseña o la entrada del diario que se quiere añadir no existe o no se puede ver. */
public class ReferencedEntryNotFoundException extends NotFoundException {

    public ReferencedEntryNotFoundException() {
        super("REFERENCED_ENTRY_NOT_FOUND", "Ese elemento ya no existe.");
    }
}
