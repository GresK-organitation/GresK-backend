package com.gresk.modules.account.domain.service;

import com.gresk.modules.account.domain.exception.WeakPasswordException;
import com.gresk.shared.domain.valueobject.Email;

import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Qué contraseñas se aceptan al registrarse: al menos {@value #MIN_LENGTH} caracteres y que no sean de las que se
 * prueban primero en un ataque. No exige mayúsculas ni símbolos: llevan a variantes previsibles.
 *
 * <p>La lista se compara sin mayúsculas, sin adornos ({@code P4ssw0rd} es {@code password}) y sin las cifras y
 * símbolos del principio y del final, así que cada entrada cubre también sus variantes con el año o un {@code !}.
 */
public class PasswordPolicy {

    public static final int MIN_LENGTH = 10;
    /** BCrypt ignora lo que pasa de 72 bytes: aceptarlo haría creer que cuenta. */
    private static final int MAX_BYTES = 72;
    private static final int MIN_DISTINCT = 4;

    private final Set<String> common;

    public PasswordPolicy(Collection<String> commonPasswords) {
        this.common = commonPasswords.stream().map(PasswordPolicy::plain).collect(Collectors.toUnmodifiableSet());
    }

    public void check(String password, Email email) {
        if (password == null || password.length() < MIN_LENGTH) throw WeakPasswordException.tooShort(MIN_LENGTH);
        if (password.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES) throw WeakPasswordException.tooLong();
        if (isCommon(password) || containsAccountName(password, email)) throw WeakPasswordException.tooCommon();
    }

    private boolean isCommon(String password) {
        String lower = password.toLowerCase(Locale.ROOT);
        return lower.chars().distinct().count() < MIN_DISTINCT
                || common.contains(plain(password))
                || common.contains(plain(lower.replaceAll("^[^\\p{L}]+|[^\\p{L}]+$", "")));
    }

    private static boolean containsAccountName(String password, Email email) {
        String name = email.value().substring(0, email.value().indexOf('@'));
        return name.length() >= 4 && password.toLowerCase(Locale.ROOT).contains(name);
    }

    /** Minúsculas y sin los cambios de letra por cifra o símbolo más usados. */
    private static String plain(String text) {
        return text.toLowerCase(Locale.ROOT)
                .replace('0', 'o').replace('1', 'i').replace('3', 'e').replace('4', 'a')
                .replace('5', 's').replace('7', 't').replace('@', 'a').replace('$', 's');
    }
}
