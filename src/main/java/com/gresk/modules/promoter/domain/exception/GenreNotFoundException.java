package com.gresk.modules.promoter.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class GenreNotFoundException extends NotFoundException {
    public GenreNotFoundException(String message) {
        super("GENRE_NOT_FOUND", message);
    }
}
