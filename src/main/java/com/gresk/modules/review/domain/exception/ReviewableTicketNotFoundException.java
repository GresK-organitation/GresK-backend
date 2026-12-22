package com.gresk.modules.review.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

/** No tiene una entrada pagada para ese evento. La respuesta no distingue si no existe o es de otra persona. */
public class ReviewableTicketNotFoundException extends NotFoundException {

    public ReviewableTicketNotFoundException() {
        super("REVIEW_TICKET_NOT_FOUND", "No encontramos una entrada tuya para este concierto.");
    }
}
