package com.gresk.modules.review.domain.model;

import com.gresk.modules.review.domain.exception.InvalidRatingException;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Pares clave-valor libres que el autor añade a su reseña (p. ej. "dresscode" → "formal").
 * Claves normalizadas a minúsculas; sin entradas en blanco ni duplicadas.
 */
public final class ReviewCustomAttributes {

    public static final int MAX_ENTRIES   = 5;
    public static final int MAX_KEY_LEN   = 30;
    public static final int MAX_VALUE_LEN = 100;

    private static final ReviewCustomAttributes EMPTY = new ReviewCustomAttributes(Map.of());

    private final Map<String, String> values;

    private ReviewCustomAttributes(Map<String, String> values) {
        this.values = Collections.unmodifiableMap(values);
    }

    public static ReviewCustomAttributes empty() {
        return EMPTY;
    }

    public static ReviewCustomAttributes of(Map<String, String> raw) {
        if (raw == null || raw.isEmpty()) return EMPTY;
        if (raw.size() > MAX_ENTRIES) {
            throw new InvalidRatingException(
                    "customAttributes must not exceed " + MAX_ENTRIES + " entries");
        }
        Map<String, String> clean = new LinkedHashMap<>();
        raw.forEach((k, v) -> {
            String key   = k == null ? "" : k.trim().toLowerCase();
            String value = v == null ? "" : v.trim();
            if (key.isEmpty() || value.isEmpty()) {
                throw new InvalidRatingException(
                        "customAttributes keys and values must not be blank");
            }
            if (key.length() > MAX_KEY_LEN || value.length() > MAX_VALUE_LEN) {
                throw new InvalidRatingException("customAttributes key max " + MAX_KEY_LEN
                        + " chars, value max " + MAX_VALUE_LEN + " chars");
            }
            if (clean.put(key, value) != null) {
                throw new InvalidRatingException("Duplicate customAttributes key: " + key);
            }
        });
        return new ReviewCustomAttributes(clean);
    }

    public static ReviewCustomAttributes reconstitute(Map<String, String> stored) {
        return stored == null || stored.isEmpty()
                ? EMPTY : new ReviewCustomAttributes(new LinkedHashMap<>(stored));
    }

    public Map<String, String> asMap() { return values; }

    public boolean isEmpty() { return values.isEmpty(); }
}
