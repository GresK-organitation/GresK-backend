package com.gresk.shared.domain;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** Operaciones con tokens y secretos compartidos. */
public final class Secrets {

    private Secrets() {}

    /**
     * Compara en tiempo constante: lo que tarda no revela cuántos caracteres coinciden. Un secreto esperado
     * vacío no coincide con nada, para que olvidarse de configurarlo no deje la puerta abierta.
     */
    public static boolean matches(String expected, String received) {
        if (expected == null || expected.isBlank() || received == null) return false;
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8), received.getBytes(StandardCharsets.UTF_8));
    }

    /** SHA-256 en hexadecimal. Solo para tokens aleatorios largos; una contraseña necesita BCrypt. */
    public static String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("La JVM no tiene SHA-256", e);
        }
    }
}
