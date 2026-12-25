package com.gresk.shared.domain.valueobject;

import java.text.Normalizer;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Identificador canónico de ciudad, normalizado a partir de texto libre:
 * sin acentos, en minúsculas y separado por guiones. Es la clave de
 * agrupación estable para el heatmap de demanda — dos formas distintas de
 * escribir la misma ciudad ("Málaga", "malaga", "MÁLAGA ") deben producir
 * el mismo slug.
 */
public record CitySlug(String value) {

    private static final Pattern VALID_SLUG = Pattern.compile("^[a-z0-9]+(-[a-z0-9]+)*$");
    private static final Pattern DIACRITICS = Pattern.compile("\\p{M}");
    private static final Pattern NON_ALPHANUMERIC_RUN = Pattern.compile("[^a-z0-9]+");
    private static final Pattern LEADING_TRAILING_DASH = Pattern.compile("^-+|-+$");

    public CitySlug {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("CitySlug value must not be blank");
        }
        if (!VALID_SLUG.matcher(value).matches()) {
            throw new IllegalArgumentException("CitySlug value is not a valid slug: " + value);
        }
    }

    public static CitySlug fromRaw(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Cannot build a CitySlug from a blank value");
        }
        String normalized = Normalizer.normalize(raw, Normalizer.Form.NFD);
        normalized = DIACRITICS.matcher(normalized).replaceAll("");
        normalized = normalized.toLowerCase();
        normalized = NON_ALPHANUMERIC_RUN.matcher(normalized).replaceAll("-");
        normalized = LEADING_TRAILING_DASH.matcher(normalized).replaceAll("");
        return new CitySlug(normalized);
    }

    /** Como {@link #fromRaw}, pero vacío si el texto falta o no tiene letras ni números. */
    public static Optional<CitySlug> tryFromRaw(String raw) {
        try {
            return Optional.of(fromRaw(raw));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
