package com.gresk.support;

import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;

/** Quién hace la petición en un test HTTP, con la misma identidad que deja el filtro del JWT, y sus ficheros. */
public final class Callers {

    /** Cabecera de un PNG: lo mínimo para que se acepte como imagen. */
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0x0D};

    private Callers() {}

    public static RequestPostProcessor fan(UUID id) {
        return as(id, "USER");
    }

    public static RequestPostProcessor promoter(UUID id) {
        return as(id, "PROMOTER");
    }

    public static RequestPostProcessor admin() {
        return as(UUID.randomUUID(), "ADMIN");
    }

    public static MockMultipartFile image(String part) {
        return new MockMultipartFile(part, "foto.png", "image/png", PNG);
    }

    /** La parte JSON de una petición multipart. */
    public static MockMultipartFile json(String part, String body) {
        return new MockMultipartFile(part, "", "application/json", body.getBytes(StandardCharsets.UTF_8));
    }

    private static RequestPostProcessor as(UUID id, String role) {
        return authentication(new UsernamePasswordAuthenticationToken(
                id.toString(), null, List.of(new SimpleGrantedAuthority("ROLE_" + role))));
    }
}
