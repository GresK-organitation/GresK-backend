package com.gresk.shared.infrastructure.security;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import lombok.extern.slf4j.Slf4j;

import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Cifrado AES-256-GCM de los tokens OAuth que se guardan en la base de datos. Formato: {@code base64(iv[12] || cifrado+tag)}.
 *
 * <p>Cada módulo tiene su clave. Sin configurar se usa una temporal, que deja ilegible lo guardado al reiniciar: solo vale en desarrollo.
 */
@Slf4j
public class TokenCipher {

    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int IV_BYTES = 12;
    private static final int TAG_BITS = 128;
    private static final int KEY_BYTES = 32;

    private final SecretKey key;
    private final SecureRandom random = new SecureRandom();

    /**
     * @param base64Key 256 bits en base64 ({@code openssl rand -base64 32})
     * @param property  de dónde sale la clave, para los avisos
     */
    public TokenCipher(String base64Key, String property) {
        this.key = base64Key == null || base64Key.isBlank() ? temporaryKey(property) : parse(base64Key, property);
    }

    public String encrypt(String text) {
        try {
            byte[] iv = new byte[IV_BYTES];
            random.nextBytes(iv);
            byte[] encrypted = cipher(Cipher.ENCRYPT_MODE, iv).doFinal(text.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(ByteBuffer.allocate(iv.length + encrypted.length).put(iv).put(encrypted).array());
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se ha podido cifrar el token", e);
        }
    }

    /** @throws IllegalStateException si se cifró con otra clave o está dañado */
    public String decrypt(String encrypted) {
        try {
            ByteBuffer buffer = ByteBuffer.wrap(Base64.getDecoder().decode(encrypted));
            byte[] iv = new byte[IV_BYTES];
            buffer.get(iv);
            byte[] content = new byte[buffer.remaining()];
            buffer.get(content);
            return new String(cipher(Cipher.DECRYPT_MODE, iv).doFinal(content), StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException | BufferUnderflowException e) {
            throw new IllegalStateException("No se ha podido descifrar el token", e);
        }
    }

    private Cipher cipher(int mode, byte[] iv) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(mode, key, new GCMParameterSpec(TAG_BITS, iv));
        return cipher;
    }

    private static SecretKey parse(String base64Key, String property) {
        byte[] bytes = Base64.getDecoder().decode(base64Key);
        if (bytes.length != KEY_BYTES) {
            throw new IllegalArgumentException(property + " tiene que ser una clave de 256 bits en base64: openssl rand -base64 32");
        }
        return new SecretKeySpec(bytes, "AES");
    }

    private static SecretKey temporaryKey(String property) {
        log.warn("{} está sin configurar: se usa una clave temporal y los tokens guardados no se podrán leer después de reiniciar", property);
        byte[] bytes = new byte[KEY_BYTES];
        new SecureRandom().nextBytes(bytes);
        return new SecretKeySpec(bytes, "AES");
    }
}
