package com.gresk.shared.infrastructure.ratelimit;

import com.gresk.shared.infrastructure.web.ProblemWriter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Límites por IP de los endpoints públicos que escriben o revelan algo. Va en la cadena de Spring Security, después
 * de CORS (para que el navegador pueda leer el 429) y antes de leer el cuerpo de la petición.
 *
 * <p>La IP es la que da el contenedor: detrás de un proxy hay que activar {@code server.forward-headers-strategy}, o
 * todo el mundo compartiría la del proxy.
 */
@Component
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {

    private record Rule(RequestMatcher requests, RateLimit limit) {}

    private static final List<Rule> RULES = List.of(
            post("/api/v1/auth/login", RateLimit.LOGIN_IP),
            post("/api/v1/auth/register/**", RateLimit.REGISTER_IP),
            new Rule(new AntPathRequestMatcher("/api/v1/auth/check-email"), RateLimit.CHECK_EMAIL_IP),
            post("/api/v1/auth/refresh", RateLimit.SESSION_IP),
            post("/api/v1/auth/logout", RateLimit.SESSION_IP),
            post("/api/v1/music-dna/cards/*/shares", RateLimit.CARD_SHARE_IP),
            post("/api/v1/email/gmail/webhook", RateLimit.WEBHOOK_IP),
            post("/api/v1/agenda/calendar-sync/webhook/**", RateLimit.WEBHOOK_IP));

    private final RateLimits limits;
    private final ProblemWriter problems;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        try {
            for (Rule rule : RULES) {
                if (rule.requests().matches(request)) limits.check(rule.limit(), request.getRemoteAddr());
            }
        } catch (RateLimitExceededException e) {
            response.setHeader(HttpHeaders.RETRY_AFTER, String.valueOf(e.retryAfterSeconds()));
            problems.write(request, response, e);
            return;
        }
        chain.doFilter(request, response);
    }

    private static Rule post(String path, RateLimit limit) {
        return new Rule(new AntPathRequestMatcher(path, HttpMethod.POST.name()), limit);
    }
}
