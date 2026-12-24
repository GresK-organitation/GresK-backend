package com.gresk.shared.infrastructure.persistence;

/** Para buscar un texto tal cual con {@code ILIKE :pattern ESCAPE '!'}: un {@code %} o un {@code _} escritos por el usuario no son comodines. */
public final class LikePattern {

    private LikePattern() {}

    public static String contains(String text) {
        return "%" + text.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
    }
}
