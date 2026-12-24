package com.gresk.shared.infrastructure.logging;

import java.util.regex.Pattern;

/**
 * Quita de un texto de log lo que no debe quedar escrito: emails, tokens y la llave de los enlaces compartidos.
 * Es la red de seguridad, no la norma: el código no escribe datos personales y usa ids.
 */
public final class SensitiveData {

    /** Deja la primera letra y el dominio: bastan para saber si dos líneas hablan de la misma cuenta. */
    private static final Pattern EMAIL = Pattern.compile(
            "([A-Za-z0-9])[A-Za-z0-9._%+-]{0,63}@([A-Za-z0-9-]{1,63}(?:\\.[A-Za-z0-9-]{1,63}){1,8})");
    private static final Pattern BEARER = Pattern.compile("(?i)\\b(bearer|basic)\\s+[A-Za-z0-9._~+/=-]{8,}");
    private static final Pattern JWT = Pattern.compile("\\beyJ[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]*");
    private static final Pattern SHARED_LINK = Pattern.compile("(/public/(?:epk/)?)(?!epk/)[A-Za-z0-9_-]{8,}");

    private SensitiveData() {}

    public static String mask(String text) {
        if (text == null || text.isEmpty()) return text;
        String masked = text;
        if (masked.indexOf('@') >= 0) masked = EMAIL.matcher(masked).replaceAll("$1***@$2");
        masked = BEARER.matcher(masked).replaceAll("$1 ***");
        if (masked.contains("eyJ")) masked = JWT.matcher(masked).replaceAll("***");
        if (masked.contains("/public/")) masked = SHARED_LINK.matcher(masked).replaceAll("$1***");
        return masked;
    }
}
