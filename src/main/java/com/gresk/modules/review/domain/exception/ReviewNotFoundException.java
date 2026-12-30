package com.gresk.modules.review.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

/** La reseña no existe o no es de quien la quiere editar: la respuesta no distingue los dos casos. */
public class ReviewNotFoundException extends NotFoundException {

    public ReviewNotFoundException() {
        super("REVIEW_NOT_FOUND", "No encontramos esta reseña.");
    }
}
