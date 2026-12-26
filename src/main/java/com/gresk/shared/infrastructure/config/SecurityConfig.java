package com.gresk.shared.infrastructure.config;

import com.gresk.shared.infrastructure.ratelimit.RateLimitFilter;
import com.gresk.shared.infrastructure.ratelimit.RateLimitProperties;
import com.gresk.shared.infrastructure.security.JwtAuthenticationFilter;
import com.gresk.shared.infrastructure.security.JwtProperties;
import com.gresk.shared.infrastructure.security.MetricsTokenFilter;
import com.gresk.shared.infrastructure.security.ProblemSecurityHandler;
import com.gresk.shared.infrastructure.web.RequestSizeFilter;
import com.gresk.shared.infrastructure.web.TraceId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer.FrameOptionsConfig;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ContentSecurityPolicyHeaderWriter;
import org.springframework.security.web.header.writers.DelegatingRequestMatcherHeaderWriter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.NegatedRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.time.Duration;
import java.util.List;

import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;

/**
 * Quién entra a cada ruta, qué orígenes pueden llamar y qué cabeceras llevan las respuestas. El porqué de cada
 * endpoint público está en {@code docs/security.md}: al añadir uno aquí, se justifica allí.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@EnableConfigurationProperties({JwtProperties.class, RateLimitProperties.class})
public class SecurityConfig {

    /** La API solo devuelve datos: el navegador no tiene que cargar nada a partir de una respuesta. */
    private static final String API_CSP = "default-src 'none'; frame-ancestors 'none'";
    /** Swagger UI sí es una página: necesita sus scripts, sus estilos y llamar a esta misma API. */
    private static final String SWAGGER_CSP = "default-src 'self'; style-src 'self' 'unsafe-inline'; "
            + "img-src 'self' data:; frame-ancestors 'none'";

    private static final RequestMatcher SWAGGER = new OrRequestMatcher(
            new AntPathRequestMatcher("/swagger-ui/**"),
            new AntPathRequestMatcher("/swagger-ui.html"));

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final RateLimitFilter rateLimitFilter;
    private final RequestSizeFilter requestSizeFilter;
    private final ProblemSecurityHandler problemSecurityHandler;
    private final List<String> allowedOrigins;
    private final MetricsTokenFilter metricsTokenFilter;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            RateLimitFilter rateLimitFilter,
            RequestSizeFilter requestSizeFilter,
            ProblemSecurityHandler problemSecurityHandler,
            @Value("${gresk.cors.allowed-origins}") List<String> allowedOrigins,
            @Value("${gresk.metrics.token:}") String metricsToken) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.rateLimitFilter = rateLimitFilter;
        this.requestSizeFilter = requestSizeFilter;
        this.problemSecurityHandler = problemSecurityHandler;
        this.allowedOrigins = allowedOrigins;
        this.metricsTokenFilter = new MetricsTokenFilter(metricsToken);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                // Sin CSRF: el access token va en una cabecera, y la cookie de sesión es SameSite=Lax y solo la
                // leen los POST de /auth
                .csrf(AbstractHttpConfigurer::disable)
                .headers(SecurityConfig::securityHeaders)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(problemSecurityHandler)
                        .accessDeniedHandler(problemSecurityHandler))
                .authorizeHttpRequests(auth -> auth
                        // Salud para el despliegue; el resto de Actuator es del equipo
                        .requestMatchers(GET, "/actuator/health/liveness", "/actuator/health/readiness").permitAll()
                        .requestMatchers(GET, MetricsTokenFilter.PATH).hasAnyRole("ADMIN", MetricsTokenFilter.ROLE)
                        .requestMatchers("/actuator/**").hasRole("ADMIN")
                        // Contrato de la API; desactivado en el perfil prod
                        .requestMatchers(GET, "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        // Registro y sesión
                        .requestMatchers(POST, "/api/v1/auth/register/user", "/api/v1/auth/register/promoter",
                                "/api/v1/auth/login", "/api/v1/auth/refresh", "/api/v1/auth/logout").permitAll()
                        .requestMatchers(GET, "/api/v1/auth/check-email").permitAll()
                        // Vuelta de Google y Microsoft tras dar permiso (state firmado) y sus avisos (token propio)
                        .requestMatchers(GET, "/api/v1/email/gmail/callback",
                                "/api/v1/agenda/calendar-sync/*/callback").permitAll()
                        .requestMatchers(POST, "/api/v1/email/gmail/webhook",
                                "/api/v1/agenda/calendar-sync/webhook/*").permitAll()
                        // Catálogo: lo que ve quien aún no tiene cuenta
                        .requestMatchers(GET, "/api/v1/events", "/api/v1/events/last-minute", "/api/v1/events/{id}",
                                "/api/v1/events/{id}/early-access").permitAll()
                        .requestMatchers(GET, "/api/v1/tendencias/chronicles", "/api/v1/tendencias/artists/**",
                                "/api/v1/tendencias/venues/**", "/api/v1/tendencias/genres/**",
                                "/api/v1/tendencias/events/**").permitAll()
                        // Enlaces para compartir: se abren sin cuenta y el token de la URL es la llave
                        .requestMatchers(GET, "/api/v1/music-dna/cards/*", "/api/v1/contracts/public/*",
                                "/api/v1/riders/*/public/*", "/api/v1/public/epk/*").permitAll()
                        .requestMatchers(POST, "/api/v1/music-dna/cards/*/shares").permitAll()
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterAfter(metricsTokenFilter, JwtAuthenticationFilter.class)
                .addFilterBefore(requestSizeFilter, JwtAuthenticationFilter.class)
                .addFilterBefore(rateLimitFilter, RequestSizeFilter.class)
                .build();
    }

    private static void securityHeaders(HeadersConfigurer<HttpSecurity> headers) {
        headers.httpStrictTransportSecurity(hsts -> hsts
                        .includeSubDomains(true)
                        .maxAgeInSeconds(Duration.ofDays(365).toSeconds()))   // solo se envía por HTTPS
                .frameOptions(FrameOptionsConfig::deny)
                .referrerPolicy(referrer -> referrer.policy(ReferrerPolicy.NO_REFERRER))
                .addHeaderWriter(new DelegatingRequestMatcherHeaderWriter(
                        new NegatedRequestMatcher(SWAGGER), new ContentSecurityPolicyHeaderWriter(API_CSP)))
                .addHeaderWriter(new DelegatingRequestMatcherHeaderWriter(
                        SWAGGER, new ContentSecurityPolicyHeaderWriter(SWAGGER_CSP)));
        // X-Content-Type-Options: nosniff y Cache-Control: no-store ya los pone Spring Security
    }

    /** Solo los orígenes de {@code GRESK_CORS_ALLOWED_ORIGINS}: con credenciales, cada uno de más es una puerta. */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(allowedOrigins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of(HttpHeaders.AUTHORIZATION, HttpHeaders.CONTENT_TYPE,
                HttpHeaders.ACCEPT, HttpHeaders.ACCEPT_LANGUAGE));
        config.setExposedHeaders(List.of(HttpHeaders.CONTENT_DISPOSITION, HttpHeaders.RETRY_AFTER, TraceId.HEADER));
        config.setAllowCredentials(true);
        config.setMaxAge(Duration.ofHours(1));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
