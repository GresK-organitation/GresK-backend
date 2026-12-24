package com.gresk.shared.infrastructure.security;

import com.gresk.shared.domain.Secrets;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Deja que Prometheus lea las métricas con un token fijo ({@code METRICS_TOKEN}): el access token de una persona caduca a los 15 minutos. Solo vale
 * para esa ruta y solo da el rol {@link #ROLE}. Sin token configurado, solo entra el equipo.
 *
 * <p>Lo crea {@code SecurityConfig}: si fuera un bean, Spring Boot lo pondría también fuera de la cadena de seguridad.
 */
public class MetricsTokenFilter extends OncePerRequestFilter {

    public static final String PATH = "/actuator/prometheus";
    public static final String ROLE = "METRICS";

    private static final int MIN_LENGTH = 32;

    private static final RequestMatcher METRICS = new AntPathRequestMatcher(PATH);

    private final String token;

    public MetricsTokenFilter(String token) {
        if (!token.isBlank() && token.length() < MIN_LENGTH) {
            throw new IllegalStateException("METRICS_TOKEN necesita " + MIN_LENGTH + " caracteres o más: openssl rand -base64 32");
        }
        this.token = token;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return token.isBlank() || !METRICS.matches(request);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && Secrets.matches("Bearer " + token, header)) {
            SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                    "metrics", null, AuthorityUtils.createAuthorityList("ROLE_" + ROLE)));
        }
        chain.doFilter(request, response);
    }
}
