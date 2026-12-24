package com.gresk.modules.trends.domain.model;

/** Recorte de textos ajenos a lo que cabe, con puntos suspensivos y sin partir un emoji por la mitad. */
final class ShortText {

    private ShortText() {}

    static String truncate(String text, int maxLength) {
        if (text.length() <= maxLength) return text;
        int end = maxLength - 1;
        if (Character.isHighSurrogate(text.charAt(end - 1))) end--;
        return text.substring(0, end).stripTrailing() + "…";
    }
}
