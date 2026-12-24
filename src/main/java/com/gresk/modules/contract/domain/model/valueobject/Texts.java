package com.gresk.modules.contract.domain.model.valueobject;

final class Texts {

    private Texts() {}

    static String blankToNull(String text) {
        return text == null || text.isBlank() ? null : text;
    }
}
