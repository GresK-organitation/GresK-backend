package com.gresk.shared.infrastructure.security;

import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JwtAuthenticationFilterTest {

    private final JwtProperties properties = properties("a");
    private final JwtAuthenticationFilter filter = new JwtAuthenticationFilter(properties);

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void unTokenNuestroIdentificaLaCuentaYSusRoles() throws Exception {
        assertThat(principalWith(token(properties).compact())).isEqualTo("cuenta");
        assertThat(SecurityContextHolder.getContext().getAuthentication().getAuthorities()).extracting("authority").containsExactly("ROLE_USER");
    }

    @Test
    void noValeUnoCaducadoDeOtroEmisorDeOtraAudienciaDeOtraClaveOSinFirma() throws Exception {
        assertThat(principalWith(token(properties).expiration(Date.from(Instant.now().minusSeconds(5))).compact())).isNull();
        assertThat(principalWith(token(properties).issuer("otro").compact())).isNull();
        assertThat(principalWith(token(properties).audience().clear().add("otra").and().compact())).isNull();
        assertThat(principalWith(token(properties("b")).compact())).isNull();
        assertThat(principalWith(Jwts.builder().subject("cuenta").issuer(properties.issuer())
                .audience().add(properties.audience()).and().compact())).isNull();
        assertThat(principalWith("no-es-un-jwt")).isNull();
    }

    private Object principalWith(String token) throws Exception {
        SecurityContextHolder.clearContext();
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);
        filter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication == null ? null : authentication.getPrincipal();
    }

    private static JwtBuilder token(JwtProperties p) {
        return Jwts.builder().subject("cuenta").issuer(p.issuer()).audience().add(p.audience()).and()
                .claim("roles", List.of("ROLE_USER")).expiration(Date.from(Instant.now().plusSeconds(60))).signWith(p.signingKey());
    }

    private static JwtProperties properties(String letter) {
        return new JwtProperties(letter.repeat(32), "gresk-backend", "gresk-api", Duration.ofMinutes(15));
    }
}
