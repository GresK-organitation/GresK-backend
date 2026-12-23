package com.gresk.modules.artist.domain.model.explore;

import com.gresk.shared.domain.exception.BusinessRuleException;
import java.util.List;

/**
 * Cómo se presenta un artista en Explora: si aparece, desde qué ciudad, con qué etiquetas
 * de estilo libres y a quién suena. Son datos públicos, distintos de los `tags` del CRM.
 */
public record ArtistExploreProfile(boolean visible, String city, List<String> styleTags, List<String> soundsLike) {

    private static final int MAX_CITY = 100;
    private static final int MAX_TAGS = 3;
    private static final int MAX_TAG_LENGTH = 30;
    private static final int MAX_REFERENCES = 2;
    private static final int MAX_REFERENCE_LENGTH = 60;

    public ArtistExploreProfile {
        city = city == null || city.isBlank() ? null : city.trim();
        if (city != null && city.length() > MAX_CITY) {
            throw new BusinessRuleException("INVALID_EXPLORE_PROFILE", "La ciudad admite hasta " + MAX_CITY + " caracteres");
        }
        styleTags = clean(styleTags, MAX_TAGS, MAX_TAG_LENGTH, "etiquetas de estilo");
        soundsLike = clean(soundsLike, MAX_REFERENCES, MAX_REFERENCE_LENGTH, "referencias");
    }

    /** Perfil de un artista que nunca se ha editado. */
    public static ArtistExploreProfile defaults() {
        return new ArtistExploreProfile(true, null, List.of(), List.of());
    }

    private static List<String> clean(List<String> values, int max, int maxLength, String what) {
        if (values == null) return List.of();
        List<String> cleaned = values.stream()
                .filter(v -> v != null && !v.isBlank())
                .map(String::trim)
                .distinct()
                .toList();
        if (cleaned.size() > max) {
            throw new BusinessRuleException("INVALID_EXPLORE_PROFILE", "Máximo " + max + " " + what);
        }
        if (cleaned.stream().anyMatch(v -> v.length() > maxLength || v.contains(","))) {
            throw new BusinessRuleException("INVALID_EXPLORE_PROFILE",
                    "Cada una de las " + what + " admite hasta " + maxLength + " caracteres y no puede llevar comas");
        }
        return cleaned;
    }
}
