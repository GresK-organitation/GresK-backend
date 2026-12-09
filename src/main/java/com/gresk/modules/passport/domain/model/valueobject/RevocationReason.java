package com.gresk.modules.passport.domain.model.valueobject;

public record RevocationReason(String code, String detail) {

    public static RevocationReason of(String code, String detail) {
        return new RevocationReason(code, detail);
    }
}
