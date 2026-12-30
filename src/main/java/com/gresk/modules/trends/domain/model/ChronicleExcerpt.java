package com.gresk.modules.trends.domain.model;

/** Un par de líneas de una crónica: lo justo para invitar a leerla en su medio. El dominio no puede guardar más. */
public record ChronicleExcerpt(String value) {

    public static final int MAX_LENGTH = 220;

    public ChronicleExcerpt {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Excerpt must not be blank");
        if (value.length() > MAX_LENGTH) throw new IllegalArgumentException("Excerpt exceeds " + MAX_LENGTH + " characters");
    }

    /** @param plainText sin HTML y con algo escrito */
    public static ChronicleExcerpt truncate(String plainText) {
        return new ChronicleExcerpt(ShortText.truncate(plainText.strip(), MAX_LENGTH));
    }
}
