package com.gresk.modules.account.domain.port.out;

/** Hash de contraseñas, lento a propósito. */
public interface PasswordHasherPort {

    String hash(String rawPassword);

    boolean matches(String rawPassword, String hashedPassword);

    /** Tarda lo mismo que {@link #matches} con un hash real: el tiempo no revela si el email tiene cuenta. */
    void simulateMatch(String rawPassword);

    /** El hash se hizo con un coste menor que el actual. */
    boolean needsRehash(String hashedPassword);
}
