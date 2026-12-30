package com.gresk.modules.passport.domain.model;

import java.util.Objects;

/** Por qué se retira un sello. */
public record RevocationReason(String code, String detail) {

    public RevocationReason {
        Objects.requireNonNull(code);
    }
}
