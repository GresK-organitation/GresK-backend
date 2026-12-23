package com.gresk.modules.artist.domain.model.profile;

import com.gresk.modules.artist.domain.exception.profile.InvalidArtistFeeException;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public record ArtistFee(String value) {

    private static final int MAX_LENGTH = 100;

    /** Cifra "2k"/"1,5k" (grupo 1) o número con punto de millar y coma decimal (grupo 2). */
    private static final Pattern AMOUNT = Pattern.compile(
            "(\\d+(?:[.,]\\d+)?)\\s*[kK]\\b|(\\d{1,3}(?:\\.\\d{3})+(?:,\\d+)?|\\d+(?:,\\d+)?)");
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("9999999999");

    public ArtistFee {
        if (value == null) {
            value = "";
        } else {
            value = value.trim();
            if (value.length() > MAX_LENGTH) {
                throw new InvalidArtistFeeException(
                        String.format("El caché no puede superar %d caracteres", MAX_LENGTH));
            }
        }
    }

    /**
     * Rango numérico del texto del caché ("800–1.200€" → 800..1200, "2k" → 2000).
     * Vacío si no contiene ninguna cifra interpretable.
     */
    public Optional<FeeRange> range() {
        Matcher m = AMOUNT.matcher(value);
        BigDecimal min = null;
        BigDecimal max = null;
        while (m.find()) {
            BigDecimal amount = m.group(1) != null
                    ? new BigDecimal(m.group(1).replace(',', '.')).multiply(BigDecimal.valueOf(1000))
                    : new BigDecimal(m.group(2).replace(".", "").replace(',', '.'));
            if (amount.compareTo(MAX_AMOUNT) > 0) return Optional.empty();
            if (min == null || amount.compareTo(min) < 0) min = amount;
            if (max == null || amount.compareTo(max) > 0) max = amount;
        }
        return min == null ? Optional.empty() : Optional.of(new FeeRange(min, max));
    }

    public boolean isEmpty() {
        return value.isEmpty();
    }

    public static ArtistFee of(String value) {
        return new ArtistFee(value);
    }

    public static ArtistFee empty() {
        return new ArtistFee("");
    }

    public static ArtistFee reconstitute(String value) {
        return new ArtistFee(value != null ? value : "");
    }

    @Override
    public String toString() {
        return value;
    }
}
